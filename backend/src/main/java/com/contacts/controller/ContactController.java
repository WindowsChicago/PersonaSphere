package com.contacts.controller;

import com.contacts.model.Contact;
import com.contacts.model.ContactAdvancedSearchRequest;
import com.contacts.model.GroupInfo;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 联系人控制器 - 处理联系人的增删改查、收藏、批量操作
 */
@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private DBUtil dbUtil;

    @Value("${page.size:6}")
    private int defaultPageSize;

    /** 分页获取联系人列表（支持按分组筛选、排序） */
    @GetMapping("/list")
    public ApiResponse getContactList(
            @RequestParam String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete,
            @RequestParam(required = false) String groupId,
            @RequestParam(defaultValue = "ctName") String sortField,
            @RequestParam(defaultValue = "ASC") String sortAsc) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        List<Contact> contacts;
        int totalCount;
        int totalPage;
        if (groupId != null && !groupId.trim().isEmpty()) {
            contacts = dbUtil.getContactsByGroup(userId, groupId, page, pageSize, ctDelete, sortField, sortAsc);
            totalCount = dbUtil.getContactCountByGroup(userId, groupId, ctDelete);
            totalPage = pageSize == -1 ? 1 : (pageSize > 0 ? (int) Math.ceil((double) totalCount / pageSize) : 0);
        } else {
            contacts = dbUtil.getContact(userId, page, pageSize, ctDelete, sortField, sortAsc);
            totalCount = dbUtil.getContactCount(userId, ctDelete);
            totalPage = dbUtil.getTotalContactPage(userId, pageSize, ctDelete);
        }
        // 批量加载分组信息（避免 N+1 查询）
        if (!contacts.isEmpty()) {
            List<String> ctIds = new ArrayList<>();
            for (Contact c : contacts) ctIds.add(c.getCtId());
            Map<String, List<GroupInfo>> groupsMap = dbUtil.getContactGroupsBatch(ctIds);
            for (Contact c : contacts) {
                List<GroupInfo> groups = groupsMap.get(c.getCtId());
                c.setGroups(groups != null ? groups : new ArrayList<>());
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", contacts);
        result.put("currentPage", page);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);
        result.put("totalCount", totalCount);
        return ApiResponse.success(result);
    }

    /** 按全字段搜索联系人（姓名/电话/邮箱/地址/QQ/微信/邮编/生日），空关键词返回全部 */
    @GetMapping("/search")
    public ApiResponse searchContact(
            @RequestParam String userId, @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        // 限制关键词长度（防止 LIKE 查询性能问题）
        if (keyword != null && keyword.length() > 200) keyword = keyword.substring(0, 200);
        // 限制 pageSize 上限
        int safePageSize = Math.min(pageSize, 100);
        List<Contact> allResults = dbUtil.searchContact(userId, keyword, ctDelete);
        // 先分页再批量加载分组信息（避免为未展示的结果加载分组）
        int total = allResults.size();
        int totalPage = safePageSize > 0 ? (int) Math.ceil((double) total / safePageSize) : 1;
        int fromIndex = (page - 1) * safePageSize;
        int toIndex = Math.min(fromIndex + safePageSize, total);
        List<Contact> pagedResults = fromIndex >= total ? new ArrayList<>() : allResults.subList(fromIndex, toIndex);
        // 批量加载当前页的分组信息
        if (!pagedResults.isEmpty()) {
            List<String> ctIds = new ArrayList<>();
            for (Contact c : pagedResults) ctIds.add(c.getCtId());
            Map<String, List<GroupInfo>> groupsMap = dbUtil.getContactGroupsBatch(ctIds);
            for (Contact c : pagedResults) {
                List<GroupInfo> groups = groupsMap.get(c.getCtId());
                c.setGroups(groups != null ? groups : new ArrayList<>());
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedResults);
        result.put("currentPage", page);
        result.put("pageSize", safePageSize);
        result.put("totalPage", totalPage);
        result.put("totalCount", total);
        return ApiResponse.success(result);
    }

    /** 高级搜索：多条件组合查询（姓名+性别+分组+收藏+生日范围） */
    @PostMapping("/advancedSearch")
    public ApiResponse advancedSearchContact(@RequestBody ContactAdvancedSearchRequest req) {
        if (req.getUserId() == null || req.getUserId().trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        List<Contact> allResults = dbUtil.advancedSearchContact(req);
        int total = allResults.size();
        int pageSize = req.getPageSize() > 0 ? Math.min(req.getPageSize(), 100) : 10;
        int page = req.getPage() > 0 ? req.getPage() : 1;
        int totalPage = (int) Math.ceil((double) total / pageSize);
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<Contact> pagedResults = fromIndex >= total ? new ArrayList<>() : allResults.subList(fromIndex, toIndex);
        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedResults);
        result.put("currentPage", page);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);
        result.put("totalCount", total);
        return ApiResponse.success(result);
    }

    /** 获取单个联系人详情（含分组信息） */
    @GetMapping("/detail")
    public ApiResponse getContactDetail(@RequestParam String ctId, @RequestParam(defaultValue = "0") int ctDelete) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        Contact contact = dbUtil.getOneContact(ctId, ctDelete);
        if (contact == null) return ApiResponse.error("联系人不存在");
        String picName = dbUtil.getContactPic(ctId);
        List<GroupInfo> groups = dbUtil.getContactGroups(ctId);
        contact.setGroups(groups);
        Map<String, Object> result = new HashMap<>();
        result.put("contact", contact);
        result.put("picName", picName != null ? picName : "default.png");
        return ApiResponse.success(result);
    }

    /** 添加新联系人，自动生成ctId */
    @PostMapping("/add")
    public ApiResponse addContact(@RequestBody Contact contact) {
        if (contact.getUserId() == null || contact.getUserId().trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (contact.getCtName() == null || contact.getCtName().trim().isEmpty()) return ApiResponse.error("联系人姓名不能为空");
        if (contact.getCtPhone() == null || contact.getCtPhone().trim().isEmpty()) return ApiResponse.error("联系人电话不能为空");
        int maxId = dbUtil.getMaxContactID();
        String newCtId = "CT" + String.format("%03d", maxId + 1);
        boolean success = dbUtil.addContact(contact.getUserId().trim(), newCtId,
                nvl(contact.getCtName()), nvl(contact.getCtMf()), nvl(contact.getCtEm()),
                nvl(contact.getCtYb()), nvl(contact.getCtWx()), nvl(contact.getCtQq()),
                nvl(contact.getCtAd()), nvl(contact.getCtBirth()), nvl(contact.getCtPhone()),
                contact.getCtFavorite() != null ? contact.getCtFavorite() : 0);
        if (success) {
            Map<String, String> res = new HashMap<>();
            res.put("ctId", newCtId);
            return ApiResponse.success("添加联系人成功", res);
        }
        return ApiResponse.error("添加联系人失败");
    }

    /** 更新联系人全部字段 */
    @PutMapping("/update")
    public ApiResponse updateContact(@RequestBody Contact contact) {
        if (contact.getCtId() == null || contact.getCtId().trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean success = dbUtil.updateContact(contact.getCtId().trim(),
                nvl(contact.getCtName()), nvl(contact.getCtMf()), nvl(contact.getCtEm()),
                nvl(contact.getCtYb()), nvl(contact.getCtWx()), nvl(contact.getCtQq()),
                nvl(contact.getCtAd()), nvl(contact.getCtBirth()), nvl(contact.getCtPhone()),
                contact.getCtFavorite() != null ? contact.getCtFavorite() : 0);
        return success ? ApiResponse.success("更新联系人成功", null) : ApiResponse.error("更新联系人失败");
    }

    /** 屏蔽联系人（移入黑名单） */
    @PutMapping("/block")
    public ApiResponse blockContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.deleteContact(ctId.trim()) ? ApiResponse.success("已加入黑名单", null) : ApiResponse.error("操作失败");
    }

    /** 从黑名单恢复联系人 */
    @PutMapping("/restore")
    public ApiResponse restoreContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.cancelDeleteContact(ctId.trim()) ? ApiResponse.success("已恢复联系人", null) : ApiResponse.error("操作失败");
    }

    /** 批量屏蔽联系人 */
    @PutMapping("/batchBlock")
    public ApiResponse batchBlock(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.deleteContact(ctId)) count++; }
        return ApiResponse.success("已屏蔽" + count + "个联系人", null);
    }

    /** 批量恢复黑名单联系人 */
    @PutMapping("/batchRestore")
    public ApiResponse batchRestore(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.cancelDeleteContact(ctId)) count++; }
        return ApiResponse.success("已恢复" + count + "个联系人", null);
    }

    /** 批量永久删除联系人及关联数据 */
    @DeleteMapping("/batchPermanent")
    public ApiResponse batchHardDelete(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.hardDeleteContact(ctId)) count++; }
        return ApiResponse.success("已永久删除" + count + "个联系人", null);
    }

    /** 永久删除单个联系人 */
    @DeleteMapping("/permanent")
    public ApiResponse hardDelete(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.hardDeleteContact(ctId.trim()) ? ApiResponse.success("已永久删除", null) : ApiResponse.error("删除失败");
    }

    /** 重置联系人头像为默认 */
    @DeleteMapping("/avatar")
    public ApiResponse resetAvatar(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.resetContactPic(ctId.trim()) ? ApiResponse.success("头像已重置", null) : ApiResponse.error("重置失败");
    }

    /** 切换收藏状态 */
    @PutMapping("/favorite")
    public ApiResponse toggleFavorite(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        String action = data.get("action");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean ok = "1".equals(action) ? dbUtil.favoriteContact(ctId.trim()) : dbUtil.unfavoriteContact(ctId.trim());
        return ok ? ApiResponse.success("ok", null) : ApiResponse.error("操作失败");
    }

    /** 批量收藏/取消收藏 */
    @PutMapping("/batchFavorite")
    public ApiResponse batchFavorite(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        boolean favorite = Boolean.TRUE.equals(data.get("favorite"));
        int count = dbUtil.batchFavorite(ctIds, favorite);
        String msg = favorite ? "已收藏" : "已取消收藏";
        return ApiResponse.success(msg + count + "个联系人", null);
    }

    /** 记录联系人访问时间（首页最近联系人功能） */
    @PutMapping("/access")
    public ApiResponse recordAccess(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean ok = dbUtil.updateContactAccessTime(ctId.trim());
        return ok ? ApiResponse.success("ok", null) : ApiResponse.error("记录失败");
    }

    /** 获取最近访问的联系人列表（首页Widget使用） */
    @GetMapping("/recent")
    public ApiResponse getRecentContacts(
            @RequestParam String userId,
            @RequestParam(defaultValue = "10") int limit) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (limit <= 0) limit = 10;
        List<Contact> contacts = dbUtil.getRecentContacts(userId.trim(), limit);
        return ApiResponse.success(contacts);
    }

    /** 获取当前最大联系人ID，用于前端生成新ID */
    @GetMapping("/maxId")
    public ApiResponse getMaxContactId() {
        int maxId = dbUtil.getMaxContactID();
        Map<String, Object> result = new HashMap<>();
        result.put("maxId", maxId);
        result.put("newId", "CT" + String.format("%03d", maxId + 1));
        return ApiResponse.success(result);
    }

    /** 导出联系人为 VCF（vCard）格式 */
    @GetMapping("/exportVcf")
    public void exportVcf(@RequestParam String userId, HttpServletResponse response) {
        if (userId == null || userId.trim().isEmpty()) {
            try {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "用户ID不能为空");
            } catch (IOException ignored) {}
            return;
        }
        List<Contact> contacts = dbUtil.getAllContactsForExport(userId.trim());
        StringBuilder vcf = new StringBuilder();
        for (Contact ct : contacts) {
            vcf.append("BEGIN:VCARD\r\n");
            vcf.append("VERSION:3.0\r\n");
            vcf.append("FN:").append(nvl(ct.getCtName())).append("\r\n");
            vcf.append("N:;").append(nvl(ct.getCtName())).append(";;;\r\n");
            if (!nvl(ct.getCtPhone()).isEmpty()) {
                vcf.append("TEL;TYPE=CELL:").append(nvl(ct.getCtPhone())).append("\r\n");
            }
            if (!nvl(ct.getCtEm()).isEmpty()) {
                vcf.append("EMAIL:").append(nvl(ct.getCtEm())).append("\r\n");
            }
            if (!nvl(ct.getCtAd()).isEmpty()) {
                vcf.append("ADR;TYPE=HOME:;;").append(escapeVcf(nvl(ct.getCtAd()))).append("\r\n");
            }
            if (!nvl(ct.getCtYb()).isEmpty()) {
                vcf.append("NOTE:邮编 ").append(nvl(ct.getCtYb())).append("\r\n");
            }
            if (!nvl(ct.getCtQq()).isEmpty()) {
                vcf.append("X-QQ:").append(nvl(ct.getCtQq())).append("\r\n");
            }
            if (!nvl(ct.getCtWx()).isEmpty()) {
                vcf.append("X-WECHAT:").append(nvl(ct.getCtWx())).append("\r\n");
            }
            if (!nvl(ct.getCtBirth()).isEmpty()) {
                vcf.append("BDAY:").append(nvl(ct.getCtBirth())).append("\r\n");
            }
            if (!nvl(ct.getCtMf()).isEmpty()) {
                vcf.append("X-GENDER:").append(nvl(ct.getCtMf())).append("\r\n");
            }
            vcf.append("END:VCARD\r\n");
        }

        try {
            String fileName = "contacts_" + userId.trim() + ".vcf";
            response.setContentType("text/vcard;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" +
                    URLEncoder.encode(fileName, "UTF-8") + "\"");
            PrintWriter writer = response.getWriter();
            writer.write(vcf.toString());
            writer.flush();
        } catch (IOException e) {
            LOGGER.error("导出VCF异常, userId: {}", userId, e);
        }
    }

    /** 解析 VCF 转义字符（importVcf 使用） */
    private String unescapeVcf(String value) {
        if (value == null) return "";
        return value.replace("\\n", "\n")
                    .replace("\\;", ";")
                    .replace("\\,", ",")
                    .replace("\\\\", "\\");
    }

    /** 从 VCF 文件批量导入联系人 */
    @PostMapping("/importVcf")
    public ApiResponse importVcf(@RequestParam String userId,
                                  @RequestParam("file") MultipartFile file) {
        if (userId == null || userId.trim().isEmpty())
            return ApiResponse.error("用户ID不能为空");
        if (file == null || file.isEmpty())
            return ApiResponse.error("请选择要导入的 VCF 文件");

        List<Map<String, String>> parsedCards = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // ---- 第一步：解析 VCF 文本 ----
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder fullVcf = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                fullVcf.append(line).append("\r\n");
            }

            // 按 VCARD 块分割
            String[] cards = fullVcf.toString().split("END:VCARD\\r?\\n");
            for (String card : cards) {
                if (!card.contains("BEGIN:VCARD")) continue;
                // 提取 BEGIN:VCARD 到 END:VCARD 之间的内容
                String body = card.substring(card.indexOf("BEGIN:VCARD") + "BEGIN:VCARD".length());
                Map<String, String> fields = new HashMap<>();
                // 处理折叠行：以空格或 tab 开头的行是上一行的续行
                StringBuilder unfolded = new StringBuilder();
                for (String l : body.split("\\r?\\n")) {
                    if (l.isEmpty()) continue;
                    if (l.startsWith(" ") || l.startsWith("\t")) {
                        unfolded.append(l.substring(1));
                    } else {
                        if (unfolded.length() > 0) unfolded.append("\n");
                        unfolded.append(l);
                    }
                }
                // 解析每个字段行
                for (String l : unfolded.toString().split("\\n")) {
                    int colonIdx = l.indexOf(':');
                    if (colonIdx <= 0) continue;
                    String key = l.substring(0, colonIdx).toUpperCase().trim();
                    String rawValue = l.substring(colonIdx + 1);
                    // 处理带参数的 key，如 TEL;TYPE=CELL → TEL
                    int semiIdx = key.indexOf(';');
                    String pureKey = semiIdx > 0 ? key.substring(0, semiIdx) : key;
                    fields.put(pureKey, unescapeVcf(rawValue));
                    // 同时保留带参数的 key（用于区分多个电话等）
                    fields.put(key, unescapeVcf(rawValue));
                }
                if (!fields.isEmpty()) {
                    parsedCards.add(fields);
                }
            }
        } catch (IOException e) {
            LOGGER.error("读取VCF文件异常", e);
            return ApiResponse.error("读取 VCF 文件失败: " + e.getMessage());
        }

        if (parsedCards.isEmpty()) {
            return ApiResponse.error("未在文件中找到有效的联系人数据");
        }

        // ---- 第二步：批量写入数据库 ----
        int successCount = 0;
        int skipCount = 0;
        int maxId = dbUtil.getMaxContactID();

        for (int i = 0; i < parsedCards.size(); i++) {
            Map<String, String> card = parsedCards.get(i);
            String ctName = firstNonEmpty(card, "FN", "N");
            // N 字段格式: 姓氏;名字;中间名;前缀;后缀
            if (ctName.isEmpty() && card.containsKey("N")) {
                String nVal = card.get("N");
                String[] parts = nVal.split(";");
                if (parts.length >= 2) {
                    ctName = (parts[0] + parts[1]).trim();
                } else {
                    ctName = parts[0].trim();
                }
            }
            if (ctName.isEmpty()) {
                skipCount++;
                errors.add("第" + (i + 1) + "条: 缺少姓名");
                continue;
            }

            String ctPhone = findPhone(card);
            if (ctPhone.isEmpty()) {
                skipCount++;
                errors.add("第" + (i + 1) + "条(" + ctName + "): 缺少电话号码");
                continue;
            }

            String ctEm = firstNonEmpty(card, "EMAIL");
            String ctAd = extractAdr(card);
            String ctBirth = firstNonEmpty(card, "BDAY");
            String ctMf = firstNonEmpty(card, "X-GENDER", "GENDER");
            String ctQq = firstNonEmpty(card, "X-QQ", "QQ");
            String ctWx = firstNonEmpty(card, "X-WECHAT", "X-WX", "WECHAT");
            String ctYb = extractNoteField(card, "邮编");

            maxId++;
            String newCtId = "CT" + String.format("%03d", maxId);
            boolean ok = dbUtil.addContact(userId.trim(), newCtId,
                    ctName, ctMf, ctEm, ctYb, ctWx, ctQq, ctAd, ctBirth, ctPhone, 0);
            if (ok) {
                successCount++;
            } else {
                skipCount++;
                maxId--; // 回退 ID
                errors.add("第" + (i + 1) + "条(" + ctName + "): 数据库写入失败");
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", parsedCards.size());
        result.put("success", successCount);
        result.put("skip", skipCount);
        result.put("errors", errors);
        LOGGER.info("VCF导入完成, userId: {}, total={}, success={}, skip={}",
                userId, parsedCards.size(), successCount, skipCount);
        return ApiResponse.success("导入完成", result);
    }

    /** 从 VCF 卡片中取第一个非空字段值 */
    private String firstNonEmpty(Map<String, String> card, String... keys) {
        for (String key : keys) {
            String val = card.get(key);
            if (val != null && !val.trim().isEmpty()) return val.trim();
        }
        return "";
    }

    /** 提取电话号码（优先 CELL，其次任意 TEL） */
    private String findPhone(Map<String, String> card) {
        for (String key : card.keySet()) {
            if (key.startsWith("TEL")) {
                String val = card.get(key);
                if (val != null && !val.trim().isEmpty()) return val.trim();
            }
        }
        return "";
    }

    /** 提取地址（ADR 字段格式: 信箱;扩展;街道;城市;省份;邮编;国家） */
    private String extractAdr(Map<String, String> card) {
        for (String key : card.keySet()) {
            if (key.startsWith("ADR")) {
                String val = card.get(key);
                if (val != null && !val.trim().isEmpty()) {
                    // 拼接非空的地址部分
                    String[] parts = val.split(";");
                    StringBuilder sb = new StringBuilder();
                    for (String p : parts) {
                        if (!p.trim().isEmpty()) {
                            if (sb.length() > 0) sb.append(" ");
                            sb.append(p.trim());
                        }
                    }
                    return sb.toString();
                }
            }
        }
        return "";
    }

    /** 从 NOTE 字段中提取特定标签的值（如 "邮编 100000" → "100000"） */
    private String extractNoteField(Map<String, String> card, String tag) {
        String note = firstNonEmpty(card, "NOTE");
        if (note.isEmpty()) return "";
        // 匹配 "标签 值" 格式
        String prefix = tag + " ";
        int idx = note.indexOf(prefix);
        if (idx >= 0) {
            String after = note.substring(idx + prefix.length());
            // 取到行尾或下一个中文字符前
            StringBuilder val = new StringBuilder();
            for (char c : after.toCharArray()) {
                if (c >= 0x4e00 && c <= 0x9fff) break; // 中文字符截断
                val.append(c);
            }
            return val.toString().trim();
        }
        return "";
    }

    /** VCF 字段值转义（处理逗号、分号、反斜杠） */
    private String escapeVcf(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace(",", "\\,")
                    .replace(";", "\\;")
                    .replace("\n", "\\n");
    }

    /**
     * 检测同名/同电话联系人
     * @param userId 用户ID
     * @param ctName 联系人姓名（可选）
     * @param ctPhone 联系人电话（可选）
     * @param excludeCtId 排除的ctId（编辑时用，可选）
     * @return 匹配的重复联系人列表
     */
    @GetMapping("/checkDuplicate")
    public ApiResponse checkDuplicate(
            @RequestParam String userId,
            @RequestParam(required = false) String ctName,
            @RequestParam(required = false) String ctPhone,
            @RequestParam(required = false) String excludeCtId) {
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        List<Contact> duplicates = dbUtil.checkDuplicateContact(userId, ctName, ctPhone, excludeCtId);
        return ApiResponse.success(duplicates);
    }

    private String nvl(String s) { return s != null ? s.trim() : ""; }

    // =============================================
    // 完整备份导出（含所有字段，JSON格式）
    // =============================================
    @GetMapping("/exportFull")
    public ApiResponse exportFull(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        List<Contact> contacts = dbUtil.getAllContactsForExport(userId);
        return ApiResponse.success(contacts);
    }

    // =============================================
    // 生日提醒：获取未来7天内过生日的联系人
    // =============================================
    @GetMapping("/birthdays")
    public ApiResponse getUpcomingBirthdays(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        List<Contact> list = dbUtil.getUpcomingBirthdays(userId, 7);
        return ApiResponse.success(list);
    }
}
