package com.contacts.controller;

import com.contacts.model.Contact;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 联系人控制器
 * 处理联系人相关请求（列表、详情、添加、更新、黑名单等）
 */
@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private DBUtil dbUtil;

    @Value("${page.size:6}")
    private int defaultPageSize;

    /**
     * 获取联系人列表（分页）
     */
    @GetMapping("/list")
    public ApiResponse getContactList(
            @RequestParam String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete) {

        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }

        List<Contact> contacts = dbUtil.getContact(userId, page, pageSize, ctDelete);
        int totalPage = dbUtil.getTotalContactPage(userId, pageSize, ctDelete);

        Map<String, Object> result = new HashMap<>();
        result.put("list", contacts);
        result.put("currentPage", page);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);

        return ApiResponse.success(result);
    }

    /**
     * 搜索联系人
     */
    @GetMapping("/search")
    public ApiResponse searchContact(
            @RequestParam String userId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "0") int ctDelete) {

        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return ApiResponse.error("搜索关键词不能为空");
        }

        List<Contact> allResults = dbUtil.searchContact(userId, keyword, ctDelete);

        // 手动分页
        int total = allResults.size();
        int totalPage = (int) Math.ceil((double) total / pageSize);
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<Contact> pagedResults;
        if (fromIndex >= total) {
            pagedResults = new ArrayList<>();
        } else {
            pagedResults = allResults.subList(fromIndex, toIndex);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedResults);
        result.put("currentPage", page);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);
        result.put("totalCount", total);

        return ApiResponse.success(result);
    }

    /**
     * 获取联系人详情
     */
    @GetMapping("/detail")
    public ApiResponse getContactDetail(
            @RequestParam String ctId,
            @RequestParam(defaultValue = "0") int ctDelete) {

        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }

        Contact contact = dbUtil.getOneContact(ctId, ctDelete);
        if (contact == null) {
            return ApiResponse.error("联系人不存在");
        }

        // 获取联系人头像
        String picName = dbUtil.getContactPic(ctId);
        Map<String, Object> result = new HashMap<>();
        result.put("contact", contact);
        result.put("picName", picName != null ? picName : "default.png");

        return ApiResponse.success(result);
    }

    /**
     * 添加联系人
     */
    @PostMapping("/add")
    public ApiResponse addContact(@RequestBody Contact contact) {
        // 参数校验
        if (contact.getUserId() == null || contact.getUserId().trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (contact.getCtName() == null || contact.getCtName().trim().isEmpty()) {
            return ApiResponse.error("联系人姓名不能为空");
        }
        if (contact.getCtPhone() == null || contact.getCtPhone().trim().isEmpty()) {
            return ApiResponse.error("联系人电话不能为空");
        }

        // 生成新的联系人ID
        int maxId = dbUtil.getMaxContactID();
        String newCtId = "CT" + String.format("%03d", maxId + 1);

        boolean success = dbUtil.addContact(
                contact.getUserId().trim(),
                newCtId,
                contact.getCtName() != null ? contact.getCtName().trim() : "",
                contact.getCtMf() != null ? contact.getCtMf().trim() : "",
                contact.getCtEm() != null ? contact.getCtEm().trim() : "",
                contact.getCtYb() != null ? contact.getCtYb().trim() : "",
                contact.getCtWx() != null ? contact.getCtWx().trim() : "",
                contact.getCtQq() != null ? contact.getCtQq().trim() : "",
                contact.getCtAd() != null ? contact.getCtAd().trim() : "",
                contact.getCtBirth() != null ? contact.getCtBirth().trim() : "",
                contact.getCtPhone() != null ? contact.getCtPhone().trim() : ""
        );

        if (success) {
            Map<String, String> result = new HashMap<>();
            result.put("ctId", newCtId);
            LOGGER.info("添加联系人成功, ctId: {}", newCtId);
            return ApiResponse.success("添加联系人成功", result);
        } else {
            return ApiResponse.error("添加联系人失败");
        }
    }

    /**
     * 更新联系人信息
     */
    @PutMapping("/update")
    public ApiResponse updateContact(@RequestBody Contact contact) {
        if (contact.getCtId() == null || contact.getCtId().trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }

        boolean success = dbUtil.updateContact(
                contact.getCtId().trim(),
                contact.getCtName() != null ? contact.getCtName().trim() : "",
                contact.getCtMf() != null ? contact.getCtMf().trim() : "",
                contact.getCtEm() != null ? contact.getCtEm().trim() : "",
                contact.getCtYb() != null ? contact.getCtYb().trim() : "",
                contact.getCtWx() != null ? contact.getCtWx().trim() : "",
                contact.getCtQq() != null ? contact.getCtQq().trim() : "",
                contact.getCtAd() != null ? contact.getCtAd().trim() : "",
                contact.getCtBirth() != null ? contact.getCtBirth().trim() : "",
                contact.getCtPhone() != null ? contact.getCtPhone().trim() : ""
        );

        if (success) {
            LOGGER.info("更新联系人成功, ctId: {}", contact.getCtId());
            return ApiResponse.success("更新联系人成功", null);
        } else {
            return ApiResponse.error("更新联系人失败");
        }
    }

    /**
     * 将联系人放入黑名单（屏蔽）
     */
    @PutMapping("/block")
    public ApiResponse blockContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }

        boolean success = dbUtil.deleteContact(ctId.trim());
        if (success) {
            LOGGER.info("屏蔽联系人成功, ctId: {}", ctId);
            return ApiResponse.success("已加入黑名单", null);
        } else {
            return ApiResponse.error("操作失败");
        }
    }

    /**
     * 恢复黑名单联系人
     */
    @PutMapping("/restore")
    public ApiResponse restoreContact(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }

        boolean success = dbUtil.cancelDeleteContact(ctId.trim());
        if (success) {
            LOGGER.info("恢复联系人成功, ctId: {}", ctId);
            return ApiResponse.success("已恢复联系人", null);
        } else {
            return ApiResponse.error("操作失败");
        }
    }

    /** 重置联系人头像 */
    @DeleteMapping("/avatar")
    public ApiResponse resetAvatar(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean ok = dbUtil.resetContactPic(ctId.trim());
        return ok ? ApiResponse.success("头像已重置", null) : ApiResponse.error("重置失败");
    }

    /**
     * 获取最大联系人ID（用于前端生成新ID）
     */
    @GetMapping("/maxId")
    public ApiResponse getMaxContactId() {
        int maxId = dbUtil.getMaxContactID();
        Map<String, Object> result = new HashMap<>();
        result.put("maxId", maxId);
        result.put("newId", "CT" + String.format("%03d", maxId + 1));
        return ApiResponse.success(result);
    }
}
