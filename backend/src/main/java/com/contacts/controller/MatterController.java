package com.contacts.controller;

import com.contacts.model.Matter;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 事项控制器
 * 处理联系人事项相关请求（查询、添加、状态更新）
 */
@RestController
@RequestMapping("/api/matter")
public class MatterController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MatterController.class);

    @Autowired
    private DBUtil dbUtil;

    /**
     * 获取当前用户的所有事项
     */
    @GetMapping("/user")
    public ApiResponse getMattersByUser(
            @RequestParam String userId,
            @RequestParam(defaultValue = "0") int matterDelete) {

        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }

        List<Matter> matters = dbUtil.getMatterUser(userId.trim(), matterDelete);
        return ApiResponse.success(matters);
    }

    /**
     * 获取当前联系人的所有事项
     */
    @GetMapping("/contact")
    public ApiResponse getMattersByContact(
            @RequestParam String ctId,
            @RequestParam(defaultValue = "0") int matterDelete) {

        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }

        List<Matter> matters = dbUtil.getMatterContact(ctId.trim(), matterDelete);
        return ApiResponse.success(matters);
    }

    /**
     * 添加事项
     */
    @PostMapping("/add")
    public ApiResponse addMatter(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        String matterTime = data.get("matterTime");
        String matter = data.get("matter");

        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }
        if (matterTime == null || matterTime.trim().isEmpty()) {
            return ApiResponse.error("事项时间不能为空");
        }
        if (matter == null || matter.trim().isEmpty()) {
            return ApiResponse.error("事项内容不能为空");
        }

        // 生成新的事项ID
        int maxId = dbUtil.getMaxMatterID();
        String newMatterId = "M" + String.format("%03d", maxId + 1);

        boolean success = dbUtil.addMatter(newMatterId, matterTime.trim(), matter.trim(), ctId.trim());
        if (success) {
            Map<String, String> result = new HashMap<>();
            result.put("matterId", newMatterId);
            LOGGER.info("添加事项成功, matterId: {}", newMatterId);
            return ApiResponse.success("添加事项成功", result);
        } else {
            return ApiResponse.error("添加事项失败");
        }
    }

    /**
     * 取消事项（将状态设为1）
     */
    @PutMapping("/cancel")
    public ApiResponse cancelMatter(@RequestBody Map<String, String> data) {
        String matterId = data.get("matterId");
        if (matterId == null || matterId.trim().isEmpty()) {
            return ApiResponse.error("事项ID不能为空");
        }

        boolean success = dbUtil.deleteMatter(matterId.trim());
        if (success) {
            LOGGER.info("取消事项成功, matterId: {}", matterId);
            return ApiResponse.success("事项已取消", null);
        } else {
            return ApiResponse.error("操作失败");
        }
    }

    /**
     * 完成事项（将状态设为2）
     */
    @PutMapping("/complete")
    public ApiResponse completeMatter(@RequestBody Map<String, String> data) {
        String matterId = data.get("matterId");
        if (matterId == null || matterId.trim().isEmpty()) {
            return ApiResponse.error("事项ID不能为空");
        }

        boolean success = dbUtil.updateMatterStatus(matterId.trim(), 2);
        if (success) {
            LOGGER.info("完成事项成功, matterId: {}", matterId);
            return ApiResponse.success("事项已完成", null);
        } else {
            return ApiResponse.error("操作失败");
        }
    }

    /**
     * 获取最大事项ID
     */
    @GetMapping("/maxId")
    public ApiResponse getMaxMatterId() {
        int maxId = dbUtil.getMaxMatterID();
        Map<String, Object> result = new HashMap<>();
        result.put("maxId", maxId);
        result.put("newId", "M" + String.format("%03d", maxId + 1));
        return ApiResponse.success(result);
    }
}
