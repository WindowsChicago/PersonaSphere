package com.contacts.controller;

import com.contacts.model.Contact;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private DBUtil dbUtil;

    @Value("${page.size:6}")
    private int defaultPageSize;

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

    @PutMapping("/update")
    public ApiResponse updateContact(@RequestBody Contact contact) {
        if (contact.getCtId() == null || contact.getCtId().trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean success = dbUtil.updateContact(contact.getCtId().trim(),
                nvl(contact.getCtName()), nvl(contact.getCtMf()), nvl(contact.getCtEm()),
                nvl(contact.getCtYb()), nvl(contact.getCtWx()), nvl(contact.getCtQq()),
                nvl(contact.getCtAd()), nvl(contact.getCtBirth()), nvl(contact.getCtPhone()));
        return success ? ApiResponse.success("更新联系人成功", null) : ApiResponse.error("更新联系人失败");
    }

    @PutMapping("/block")
    public ApiResponse blockContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.deleteContact(ctId.trim()) ? ApiResponse.success("已加入黑名单", null) : ApiResponse.error("操作失败");
    }

    @PutMapping("/restore")
    public ApiResponse restoreContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.cancelDeleteContact(ctId.trim()) ? ApiResponse.success("已恢复联系人", null) : ApiResponse.error("操作失败");
    }

    @PutMapping("/batchBlock")
    public ApiResponse batchBlock(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.deleteContact(ctId)) count++; }
        return ApiResponse.success("已屏蔽" + count + "个联系人", null);
    }

    @PutMapping("/batchRestore")
    public ApiResponse batchRestore(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.cancelDeleteContact(ctId)) count++; }
        return ApiResponse.success("已恢复" + count + "个联系人", null);
    }

    @DeleteMapping("/batchPermanent")
    public ApiResponse batchHardDelete(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ctIds = (List<String>) data.get("ctIds");
        if (ctIds == null || ctIds.isEmpty()) return ApiResponse.error("请选择联系人");
        int count = 0;
        for (String ctId : ctIds) { if (dbUtil.hardDeleteContact(ctId)) count++; }
        return ApiResponse.success("已永久删除" + count + "个联系人", null);
    }

    @DeleteMapping("/permanent")
    public ApiResponse hardDelete(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.hardDeleteContact(ctId.trim()) ? ApiResponse.success("已永久删除", null) : ApiResponse.error("删除失败");
    }

    @DeleteMapping("/avatar")
    public ApiResponse resetAvatar(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        return dbUtil.resetContactPic(ctId.trim()) ? ApiResponse.success("头像已重置", null) : ApiResponse.error("重置失败");
    }

    @PutMapping("/favorite")
    public ApiResponse toggleFavorite(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        String action = data.get("action");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean ok = "1".equals(action) ? dbUtil.favoriteContact(ctId.trim()) : dbUtil.unfavoriteContact(ctId.trim());
        return ok ? ApiResponse.success("ok", null) : ApiResponse.error("操作失败");
    }

    @GetMapping("/maxId")
    public ApiResponse getMaxContactId() {
        int maxId = dbUtil.getMaxContactID();
        Map<String, Object> result = new HashMap<>();
        result.put("maxId", maxId);
        result.put("newId", "CT" + String.format("%03d", maxId + 1));
        return ApiResponse.success(result);
    }

    private String nvl(String s) { return s != null ? s.trim() : ""; }
}
