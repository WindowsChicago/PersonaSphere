package com.contacts.controller;

import com.contacts.model.Contact;
import com.contacts.model.GroupInfo;
import com.contacts.model.Matter;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.*;

/**
 * 备份还原控制器
 * 支持三种备份模式：全局备份、个性设置备份、联系人数据备份
 */
@RestController
@RequestMapping("/api/backup")
public class BackupController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BackupController.class);

    @Autowired
    private DBUtil dbUtil;

    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;

    // =============================================
    // 1. 全局备份（除密码外的全部数据）
    // =============================================

    /** 导出全局备份：联系人 + 事项 + 设置 + 头像/壁纸（Base64内嵌，自包含） */
    @GetMapping("/global")
    public ApiResponse exportGlobal(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty())
            return ApiResponse.error("用户ID不能为空");
        if (dbUtil.getUser(userId.trim()) == null)
            return ApiResponse.error("用户不存在");

        List<Contact> contacts = dbUtil.getAllContactsIncludingBlockedForExport(userId.trim());
        List<Matter> matters = dbUtil.getAllMattersForExport(userId.trim());
        List<GroupInfo> groupDefs = dbUtil.getUserGroups(userId.trim());
        String settingsJson = dbUtil.getUserSettings(userId.trim());
        String userPic = dbUtil.getUserPic(userId.trim());

        // 联系人头像：Base64 内嵌（与用户头像/壁纸一致，保证跨服务器可还原）
        for (Contact c : contacts) {
            if (c.getPicName() != null && !c.getPicName().isEmpty()) {
                String b64 = fileToBase64(c.getPicName());
                if (b64 != null) {
                    c.setPicBase64(b64);
                }
            }
        }

        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("version", "3.3");
        backup.put("type", "global");
        backup.put("exportedAt", new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date()));
        backup.put("contacts", contacts);
        backup.put("matters", matters);
        backup.put("groupDefs", groupDefs);
        backup.put("settings", settingsJson != null ? settingsJson : "{}");

        // 头像：Base64 内嵌
        if (userPic != null && !userPic.isEmpty()) {
            String b64 = fileToBase64(userPic);
            if (b64 != null) {
                backup.put("userPicBase64", b64);
                backup.put("userPicName", userPic);
            }
        }

        // 壁纸：从 settings JSON 中找到URL，Base64 内嵌文件
        if (settingsJson != null) {
            String marker = "/uploads/wallpaper_";
            int idx = settingsJson.indexOf(marker);
            if (idx >= 0) {
                int end = settingsJson.indexOf("\"", idx);
                if (end < 0) end = settingsJson.length();
                String url = settingsJson.substring(idx, end);
                String fileName = url.substring(url.lastIndexOf('/') + 1);
                String b64 = fileToBase64(fileName);
                if (b64 != null) {
                    backup.put("wallpaperBase64", b64);
                    backup.put("wallpaperName", fileName);
                }
            }
        }

        LOGGER.info("全局备份导出成功, userId: {}, 联系人: {}, 事项: {}, 分组: {}, 头像: {}, 壁纸: {}",
                userId, contacts.size(), matters.size(), groupDefs.size(),
                backup.containsKey("userPicBase64"),
                backup.containsKey("wallpaperBase64"));
        return ApiResponse.success(backup);
    }

    /** 从全局备份还原（头像/壁纸由Base64解码写入，不依赖源文件） */
    @PostMapping("/global/restore")
    public ApiResponse restoreGlobal(@RequestBody Map<String, Object> backup,
                                     @RequestParam String targetUserId) {
        if (backup == null || !"global".equals(backup.get("type")))
            return ApiResponse.error("无效的全局备份文件");
        if (targetUserId == null || targetUserId.trim().isEmpty())
            return ApiResponse.error("目标用户ID不能为空");
        if (dbUtil.getUser(targetUserId.trim()) == null)
            return ApiResponse.error("目标用户不存在");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> contacts = (List<Map<String, Object>>) backup.get("contacts");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> matters = (List<Map<String, Object>>) backup.get("matters");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> groupDefs = (List<Map<String, Object>>) backup.get("groupDefs");
        String settingsJson = (String) backup.get("settings");
        String userPicBase64 = (String) backup.get("userPicBase64");
        String userPicName = (String) backup.get("userPicName");
        String wallpaperBase64 = (String) backup.get("wallpaperBase64");

        // 先还原分组定义
        int groupsRestored = restoreGroupDefinitions(targetUserId.trim(), groupDefs);

        // 清空当前用户现有数据 + 导入联系人/事项（自动重分配ID）
        Map<String, Object> importResult = restoreContactsAndMatters(targetUserId.trim(), contacts, matters);
        importResult.put("groupsRestored", groupsRestored);

        // 头像：Base64 解码写入
        boolean picOk = false;
        if (userPicBase64 != null && !userPicBase64.isEmpty()) {
            picOk = base64ToUserPic(userPicBase64, userPicName, targetUserId.trim());
        }
        importResult.put("avatarRestored", picOk);

        // 壁纸：Base64 解码写入，更新设置中的 URL
        boolean wallpaperOk = false;
        if (wallpaperBase64 != null && !wallpaperBase64.isEmpty()) {
            String newUrl = base64ToWallpaper(wallpaperBase64, targetUserId.trim());
            if (newUrl != null && settingsJson != null) {
                // 替换设置JSON中的壁纸URL
                String marker = "/uploads/wallpaper_";
                int idx = settingsJson.indexOf(marker);
                if (idx >= 0) {
                    int end = settingsJson.indexOf("\"", idx);
                    if (end < 0) end = settingsJson.length();
                    settingsJson = settingsJson.substring(0, idx) + newUrl + settingsJson.substring(end);
                } else {
                    // 原来没有壁纸URL，需要注入（settings是JSON字符串）
                    settingsJson = settingsJson.replaceFirst("\\}$", ",\"wallpaper\":\"" + newUrl + "\"}");
                }
                wallpaperOk = true;
            }
        }
        importResult.put("wallpaperRestored", wallpaperOk);

        // 保存设置（含更新后的壁纸URL）
        boolean settingsOk = false;
        if (settingsJson != null) {
            settingsOk = dbUtil.saveUserSettings(targetUserId.trim(), settingsJson);
        }
        importResult.put("settingsRestored", settingsOk);

        LOGGER.info("全局备份还原完成, targetUserId: {}, 联系人: {}/{}, 事项: {}/{}, 分组: {}, 设置: {}, 头像: {}, 壁纸: {}",
                targetUserId,
                importResult.get("contactsImported"),
                (int)importResult.get("contactsImported") + (int)importResult.get("contactsFailed"),
                importResult.get("mattersImported"),
                (int)importResult.get("mattersImported") + (int)importResult.get("mattersFailed"),
                groupsRestored,
                settingsOk, picOk, wallpaperOk);
        return ApiResponse.success("全局备份还原完成", importResult);
    }

    // =============================================
    // 2. 个性设置备份（仅主题、天气等偏好）
    // =============================================

    /** 导出个性设置 */
    @GetMapping("/settings")
    public ApiResponse exportSettings(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty())
            return ApiResponse.error("用户ID不能为空");
        if (dbUtil.getUser(userId.trim()) == null)
            return ApiResponse.error("用户不存在");

        String settingsJson = dbUtil.getUserSettings(userId.trim());

        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("version", "3.0");
        backup.put("type", "settings");
        backup.put("exportedAt", new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date()));
        backup.put("settings", settingsJson != null ? settingsJson : "{}");

        LOGGER.info("个性设置备份导出成功, userId: {}", userId);
        return ApiResponse.success(backup);
    }

    /** 还原个性设置到当前用户 */
    @PostMapping("/settings/restore")
    public ApiResponse restoreSettings(@RequestBody Map<String, Object> backup,
                                       @RequestParam String targetUserId) {
        if (backup == null)
            return ApiResponse.error("无效的备份文件");

        String type = (String) backup.get("type");
        if (!"settings".equals(type) && !"global".equals(type))
            return ApiResponse.error("无效的个性设置备份文件");

        if (targetUserId == null || targetUserId.trim().isEmpty())
            return ApiResponse.error("目标用户ID不能为空");
        if (dbUtil.getUser(targetUserId.trim()) == null)
            return ApiResponse.error("目标用户不存在");

        Object settingsObj = backup.get("settings");
        String settingsJson;
        if (settingsObj instanceof String) {
            settingsJson = (String) settingsObj;
        } else {
            settingsJson = settingsObj != null ? settingsObj.toString() : "{}";
        }

        boolean ok = dbUtil.saveUserSettings(targetUserId.trim(), settingsJson);

        LOGGER.info("个性设置还原完成, targetUserId: {}, success: {}", targetUserId, ok);
        return ok ? ApiResponse.success("个性设置已还原", null)
                  : ApiResponse.error("个性设置还原失败");
    }

    // =============================================
    // 3. 联系人数据备份（联系人+黑名单+事项）
    // =============================================

    /** 导出联系人数据 */
    @GetMapping("/contacts")
    public ApiResponse exportContacts(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty())
            return ApiResponse.error("用户ID不能为空");
        if (dbUtil.getUser(userId.trim()) == null)
            return ApiResponse.error("用户不存在");

        List<Contact> contacts = dbUtil.getAllContactsIncludingBlockedForExport(userId.trim());
        List<Matter> matters = dbUtil.getAllMattersForExport(userId.trim());
        List<GroupInfo> groupDefs = dbUtil.getUserGroups(userId.trim());

        // 联系人头像：Base64 内嵌
        for (Contact c : contacts) {
            if (c.getPicName() != null && !c.getPicName().isEmpty()) {
                String b64 = fileToBase64(c.getPicName());
                if (b64 != null) {
                    c.setPicBase64(b64);
                }
            }
        }

        Map<String, Object> backup = new LinkedHashMap<>();
        backup.put("version", "3.1");
        backup.put("type", "contacts");
        backup.put("exportedAt", new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date()));
        backup.put("contacts", contacts);
        backup.put("matters", matters);
        backup.put("groupDefs", groupDefs);

        LOGGER.info("联系人数据备份导出成功, userId: {}, 联系人: {}, 事项: {}, 分组: {}",
                userId, contacts.size(), matters.size(), groupDefs.size());
        return ApiResponse.success(backup);
    }

    /** 还原联系人数据到当前用户（重新分配ID避免跨用户冲突） */
    @PostMapping("/contacts/restore")
    public ApiResponse restoreContacts(@RequestBody Map<String, Object> backup,
                                       @RequestParam String targetUserId) {
        if (backup == null || !"contacts".equals(backup.get("type")))
            return ApiResponse.error("无效的联系人数据备份文件");
        if (targetUserId == null || targetUserId.trim().isEmpty())
            return ApiResponse.error("目标用户ID不能为空");
        if (dbUtil.getUser(targetUserId.trim()) == null)
            return ApiResponse.error("目标用户不存在");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> contacts = (List<Map<String, Object>>) backup.get("contacts");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> matters = (List<Map<String, Object>>) backup.get("matters");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> groupDefs = (List<Map<String, Object>>) backup.get("groupDefs");

        // 先还原分组定义
        int groupsRestored = restoreGroupDefinitions(targetUserId.trim(), groupDefs);

        Map<String, Object> result = restoreContactsAndMatters(targetUserId.trim(), contacts, matters);
        result.put("groupsRestored", groupsRestored);

        LOGGER.info("联系人数据还原完成, targetUserId: {}, 联系人: {}/{}, 事项: {}/{}, 分组: {}",
                targetUserId,
                result.get("contactsImported"),
                (int)result.get("contactsImported") + (int)result.get("contactsFailed"),
                result.get("mattersImported"),
                (int)result.get("mattersImported") + (int)result.get("mattersFailed"),
                groupsRestored);
        return ApiResponse.success("联系人数据还原完成", result);
    }

    // =============================================
    // 辅助方法
    // =============================================

    /**
     * 还原分组定义（先清空旧分组，再插入备份中的分组）
     * @return 还原的分组数量
     */
    private int restoreGroupDefinitions(String targetUserId, List<Map<String, Object>> groupDefs) {
        if (groupDefs == null || groupDefs.isEmpty()) return 0;

        // 先清空当前用户的所有分组（同时删除contact_group关联）
        dbUtil.deleteAllGroupsByUser(targetUserId);

        int count = 0;
        for (Map<String, Object> g : groupDefs) {
            String groupId = (String) g.get("groupId");
            String groupName = (String) g.get("groupName");
            String groupColor = (String) g.get("groupColor");
            if (groupId != null && groupName != null) {
                if (dbUtil.addGroup(targetUserId, groupId, groupName, groupColor))
                    count++;
            }
        }
        LOGGER.info("restoreGroupDefinitions: targetUserId={}, 还原 {} 个分组", targetUserId, count);
        return count;
    }

    /**
     * 还原联系人和事项（重新分配ID，建立 oldCtId→newCtId 映射）
     */
    private Map<String, Object> restoreContactsAndMatters(String targetUserId,
            List<Map<String, Object>> contacts, List<Map<String, Object>> matters) {
        // 清空当前用户现有数据（含contact_group、contact_pic_info、matter_info、contact_info）
        dbUtil.deleteAllContactsByUser(targetUserId);

        int contactOk = 0, contactFail = 0;
        int matterOk = 0, matterFail = 0;

        // 旧ctId → 新ctId 映射
        Map<String, String> ctIdMap = new LinkedHashMap<>();

        // 获取当前全局最大ID
        int maxContactId = dbUtil.getMaxContactID();
        int contactSeq = maxContactId + 1;

        // 第一步：导入联系人，分配新ID（含头像picName和分组groups）
        if (contacts != null) {
            for (Map<String, Object> c : contacts) {
                String oldCtId = (String) c.get("ctId");
                String newCtId = "CT" + String.format("%03d", contactSeq++);
                ctIdMap.put(oldCtId, newCtId);

                Contact contact = mapToContact(c, targetUserId);
                contact.setCtId(newCtId);
                // 联系人头像：Base64 解码写入文件
                if (contact.getPicBase64() != null && !contact.getPicBase64().isEmpty()) {
                    String newPicName = base64ToContactPic(contact.getPicBase64(), newCtId, contact.getPicName());
                    if (newPicName != null) {
                        contact.setPicName(newPicName);
                    }
                }
                if (dbUtil.addContactWithId(contact)) contactOk++;
                else contactFail++;
            }
        }

        // 获取当前全局最大事项ID
        int maxMatterId = dbUtil.getMaxMatterID();
        int matterSeq = maxMatterId + 1;

        // 第二步：导入事项，翻译ctId引用，分配新ID（含repeatType/repeatEnd）
        if (matters != null) {
            for (Map<String, Object> m : matters) {
                String oldCtId = (String) m.get("ctId");
                String newCtId = ctIdMap.get(oldCtId);
                // 如果联系人不存在（可能导入失败），跳过该事项
                if (newCtId == null) {
                    matterFail++;
                    continue;
                }
                String newMatterId = "M" + String.format("%03d", matterSeq++);
                String matterTime = (String) m.get("matterTime");
                String matter = (String) m.get("matter");
                Integer matterDelete = toInt(m.get("matterDelete"), 0);
                String repeatType = (String) m.get("repeatType");
                String repeatEnd = (String) m.get("repeatEnd");
                if (dbUtil.addMatterWithId(newMatterId, matterTime, matter, newCtId,
                        matterDelete, repeatType, repeatEnd))
                    matterOk++;
                else matterFail++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("contactsImported", contactOk);
        result.put("contactsFailed", contactFail);
        result.put("mattersImported", matterOk);
        result.put("mattersFailed", matterFail);
        return result;
    }

    private Contact mapToContact(Map<String, Object> map, String userId) {
        Contact c = new Contact();
        c.setUserId(userId);
        c.setCtId((String) map.get("ctId"));
        c.setCtName((String) map.get("ctName"));
        c.setCtPhone((String) map.get("ctPhone"));
        c.setCtMf((String) map.get("ctMf"));
        c.setCtEm((String) map.get("ctEm"));
        c.setCtYb((String) map.get("ctYb"));
        c.setCtWx((String) map.get("ctWx"));
        c.setCtQq((String) map.get("ctQq"));
        c.setCtAd((String) map.get("ctAd"));
        c.setCtBirth((String) map.get("ctBirth"));
        c.setCtFavorite(toInt(map.get("ctFavorite"), 0));
        c.setCtDelete(toInt(map.get("ctDelete"), 0));
        // 还原联系人头像文件名和Base64数据
        c.setPicName((String) map.get("picName"));
        c.setPicBase64((String) map.get("picBase64"));
        // 还原联系人分组
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> groupsList = (List<Map<String, Object>>) map.get("groups");
        if (groupsList != null && !groupsList.isEmpty()) {
            List<GroupInfo> groups = new ArrayList<>();
            for (Map<String, Object> g : groupsList) {
                GroupInfo gi = new GroupInfo();
                gi.setGroupId((String) g.get("groupId"));
                gi.setGroupName((String) g.get("groupName"));
                gi.setGroupColor((String) g.get("groupColor"));
                groups.add(gi);
            }
            c.setGroups(groups);
        }
        return c;
    }

    private int toInt(Object val, int defaultVal) {
        if (val == null) return defaultVal;
        if (val instanceof Number) return ((Number) val).intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    // =============================================
    // 文件 ↔ Base64 工具方法
    // =============================================

    /** 读取 uploads/ 下的文件，返回 Base64 字符串 */
    private String fileToBase64(String fileName) {
        try {
            File file = new File(uploadPath, fileName);
            if (!file.exists()) {
                LOGGER.warn("fileToBase64: 文件不存在: {}", file.getAbsolutePath());
                return null;
            }
            byte[] bytes = Files.readAllBytes(file.toPath());
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            LOGGER.error("fileToBase64异常, fileName: {}", fileName, e);
            return null;
        }
    }

    /** Base64 解码并写为当前用户的头像，更新 DB */
    private boolean base64ToUserPic(String base64, String srcPicName, String targetUserId) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64);
            String suffix = "";
            if (srcPicName != null) {
                int dot = srcPicName.lastIndexOf('.');
                if (dot > 0) suffix = srcPicName.substring(dot);
            }
            String targetName = "user_" + targetUserId + suffix;
            Path targetPath = Paths.get(uploadPath, targetName);
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, bytes);

            boolean dbOk = dbUtil.updateUserPic(targetUserId, targetName);
            LOGGER.info("base64ToUserPic: → {}, dbOk={}", targetName, dbOk);
            return dbOk;
        } catch (IOException e) {
            LOGGER.error("base64ToUserPic异常, targetUserId: {}", targetUserId, e);
            return false;
        }
    }

    /** Base64 解码并写为当前用户的壁纸，返回新 URL */
    private String base64ToWallpaper(String base64, String targetUserId) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64);
            String targetName = "wallpaper_" + targetUserId + "_" + System.currentTimeMillis() + ".jpg";
            Path targetPath = Paths.get(uploadPath, targetName);
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, bytes);

            String url = "/uploads/" + targetName;
            LOGGER.info("base64ToWallpaper: → {}", url);
            return url;
        } catch (IOException e) {
            LOGGER.error("base64ToWallpaper异常, targetUserId: {}", targetUserId, e);
            return null;
        }
    }

    /** Base64 解码并写为联系人头像，返回新文件名 */
    private String base64ToContactPic(String base64, String newCtId, String srcPicName) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64);
            // 保留原文件扩展名
            String suffix = ".jpg";
            if (srcPicName != null) {
                int dot = srcPicName.lastIndexOf('.');
                if (dot > 0) suffix = srcPicName.substring(dot);
            }
            String targetName = newCtId + "_avatar" + suffix;
            Path targetPath = Paths.get(uploadPath, targetName);
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, bytes);

            LOGGER.info("base64ToContactPic: ctId={} → {}", newCtId, targetName);
            return targetName;
        } catch (IOException e) {
            LOGGER.error("base64ToContactPic异常, ctId: {}", newCtId, e);
            return null;
        }
    }
}
