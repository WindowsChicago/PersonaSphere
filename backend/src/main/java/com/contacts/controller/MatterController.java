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
     * 全字段搜索事项（按事项内容、联系人姓名），空关键词返回全部（不限状态）
     */
    @GetMapping("/search")
    public ApiResponse searchMatters(
            @RequestParam String userId,
            @RequestParam(defaultValue = "") String keyword) {
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        List<Matter> matters = dbUtil.searchMatter(userId.trim(), keyword);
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
     * 添加事项（支持重复规则标签）
     */
    @PostMapping("/add")
    public ApiResponse addMatter(@RequestBody Map<String, String> data) {
        String ctId = data.get("ctId");
        String matterTime = data.get("matterTime");
        String matter = data.get("matter");
        String repeatType = data.get("repeatType");
        String repeatEnd = data.get("repeatEnd");

        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }
        if (matterTime == null || matterTime.trim().isEmpty()) {
            return ApiResponse.error("事项时间不能为空");
        }
        if (matter == null || matter.trim().isEmpty()) {
            return ApiResponse.error("事项内容不能为空");
        }

        int maxId = dbUtil.getMaxMatterID();
        String newMatterId = "M" + String.format("%03d", maxId + 1);

        boolean success = dbUtil.addMatter(newMatterId, matterTime.trim(), matter.trim(), ctId.trim(), repeatType, repeatEnd);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("matterId", newMatterId);
            LOGGER.info("添加事项成功, matterId: {}, repeatType: {}", newMatterId, repeatType);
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

    /** 获取即将到期的事项（7天内） */
    @GetMapping("/upcoming")
    public ApiResponse getUpcoming(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        return ApiResponse.success(dbUtil.getUpcomingMatters(userId.trim()));
    }

    @DeleteMapping("/permanent")
    public ApiResponse hardDelete(@RequestParam String matterId) {
        if (matterId == null || matterId.trim().isEmpty()) return ApiResponse.error("事项ID不能为空");
        return dbUtil.hardDeleteMatter(matterId.trim()) ? ApiResponse.success("已永久删除", null) : ApiResponse.error("删除失败");
    }

    @PutMapping("/batchComplete")
    public ApiResponse batchComplete(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) data.get("ids");
        if (ids == null || ids.isEmpty()) return ApiResponse.error("请选择事项");
        int count = 0;
        for (String id : ids) { if (dbUtil.updateMatterStatus(id, 2)) count++; }
        return ApiResponse.success("已完成" + count + "个事项", null);
    }

    @PutMapping("/batchCancel")
    public ApiResponse batchCancel(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) data.get("ids");
        if (ids == null || ids.isEmpty()) return ApiResponse.error("请选择事项");
        int count = 0;
        for (String id : ids) { if (dbUtil.deleteMatter(id)) count++; }
        return ApiResponse.success("已取消" + count + "个事项", null);
    }

    @DeleteMapping("/batchPermanent")
    public ApiResponse batchHardDelete(@RequestBody Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) data.get("ids");
        if (ids == null || ids.isEmpty()) return ApiResponse.error("请选择事项");
        int count = 0;
        for (String id : ids) { if (dbUtil.hardDeleteMatter(id)) count++; }
        return ApiResponse.success("已永久删除" + count + "个事项", null);
    }

    @GetMapping("/maxId")
    public ApiResponse getMaxMatterId() {
        int maxId = dbUtil.getMaxMatterID();
        Map<String, Object> result = new HashMap<>();
        result.put("maxId", maxId);
        result.put("newId", "M" + String.format("%03d", maxId + 1));
        return ApiResponse.success(result);
    }

    /**
     * 获取单个事项详情
     */
    @GetMapping("/detail")
    public ApiResponse getMatterDetail(@RequestParam String matterId) {
        if (matterId == null || matterId.trim().isEmpty()) {
            return ApiResponse.error("事项ID不能为空");
        }
        Matter matter = dbUtil.getMatterById(matterId.trim());
        if (matter == null) {
            return ApiResponse.error("事项不存在");
        }
        return ApiResponse.success(matter);
    }

    /**
     * 获取指定用户某年某月的事项（日历视图）
     */
    @GetMapping("/calendar")
    public ApiResponse getCalendarMatters(
            @RequestParam String userId,
            @RequestParam int year,
            @RequestParam int month) {
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (month < 1 || month > 12) {
            return ApiResponse.error("月份必须在1-12之间");
        }
        List<Matter> matters = dbUtil.getMattersByMonth(userId.trim(), year, month);
        return ApiResponse.success(matters);
    }

    /**
     * 拖拽调整事项时间（仅更新时间字段）
     */
    @PutMapping("/updateTime")
    public ApiResponse updateMatterTime(@RequestBody Map<String, String> data) {
        String matterId = data.get("matterId");
        String matterTime = data.get("matterTime");
        if (matterId == null || matterId.trim().isEmpty()) {
            return ApiResponse.error("事项ID不能为空");
        }
        if (matterTime == null || matterTime.trim().isEmpty()) {
            return ApiResponse.error("事项时间不能为空");
        }
        boolean success = dbUtil.updateMatterTime(matterId.trim(), matterTime.trim());
        if (success) {
            LOGGER.info("拖拽更新事项时间成功, matterId: {}, newTime: {}", matterId, matterTime);
            return ApiResponse.success("更新成功", null);
        } else {
            return ApiResponse.error("更新失败");
        }
    }

    /**
     * 更新事项内容（联系人、时间、内容、重复规则）
     */
    @PutMapping("/update")
    public ApiResponse updateMatter(@RequestBody Map<String, String> data) {
        String matterId = data.get("matterId");
        String ctId = data.get("ctId");
        String matterTime = data.get("matterTime");
        String matter = data.get("matter");
        String repeatType = data.get("repeatType");
        String repeatEnd = data.get("repeatEnd");

        if (matterId == null || matterId.trim().isEmpty()) {
            return ApiResponse.error("事项ID不能为空");
        }
        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }
        if (matterTime == null || matterTime.trim().isEmpty()) {
            return ApiResponse.error("事项时间不能为空");
        }
        if (matter == null || matter.trim().isEmpty()) {
            return ApiResponse.error("事项内容不能为空");
        }

        boolean success = dbUtil.updateMatter(matterId.trim(), ctId.trim(), matterTime.trim(), matter.trim(), repeatType, repeatEnd);
        if (success) {
            LOGGER.info("更新事项成功, matterId: {}", matterId);
            return ApiResponse.success("更新事项成功", null);
        } else {
            return ApiResponse.error("更新事项失败");
        }
    }
}
