package com.contacts.controller;

import com.contacts.model.Contact;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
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

    /** 分页获取联系人列表 */
    @GetMapping("/list")
    public ApiResponse getContactList(
            @RequestParam String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        List<Contact> contacts = dbUtil.getContact(userId, page, pageSize, ctDelete);
        int totalPage = dbUtil.getTotalContactPage(userId, pageSize, ctDelete);
        Map<String, Object> result = new HashMap<>();
        result.put("list", contacts);
        result.put("currentPage", page);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);
        return ApiResponse.success(result);
    }

    /** 按姓名或电话搜索联系人 */
    @GetMapping("/search")
    public ApiResponse searchContact(
            @RequestParam String userId, @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (keyword == null || keyword.trim().isEmpty()) return ApiResponse.error("搜索关键词不能为空");
        List<Contact> allResults = dbUtil.searchContact(userId, keyword, ctDelete);
        int total = allResults.size();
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

    /** 获取单个联系人详情 */
    @GetMapping("/detail")
    public ApiResponse getContactDetail(@RequestParam String ctId, @RequestParam(defaultValue = "0") int ctDelete) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        Contact contact = dbUtil.getOneContact(ctId, ctDelete);
        if (contact == null) return ApiResponse.error("联系人不存在");
        String picName = dbUtil.getContactPic(ctId);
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
                nvl(contact.getCtAd()), nvl(contact.getCtBirth()), nvl(contact.getCtPhone()));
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
                nvl(contact.getCtAd()), nvl(contact.getCtBirth()), nvl(contact.getCtPhone()));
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

    /** VCF 字段值转义（处理逗号、分号、反斜杠） */
    private String escapeVcf(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace(",", "\\,")
                    .replace(";", "\\;")
                    .replace("\n", "\\n");
    }

    private String nvl(String s) { return s != null ? s.trim() : ""; }
}
