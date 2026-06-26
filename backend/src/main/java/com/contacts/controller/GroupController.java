package com.contacts.controller;

import com.contacts.model.GroupInfo;
import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 联系人分组控制器 - 管理分组CRUD及联系人-分组关联
 */
@RestController
@RequestMapping("/api/group")
public class GroupController {

    private static final Logger LOGGER = LoggerFactory.getLogger(GroupController.class);

    @Autowired
    private DBUtil dbUtil;

    /** 获取用户的所有分组（含联系人数量） */
    @GetMapping("/list")
    public ApiResponse getUserGroups(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        List<GroupInfo> groups = dbUtil.getUserGroups(userId.trim());
        return ApiResponse.success(groups);
    }

    /** 添加新分组 */
    @PostMapping("/add")
    public ApiResponse addGroup(@RequestBody Map<String, String> data) {
        String userId = data.get("userId");
        String groupName = data.get("groupName");
        String groupColor = data.get("groupColor");
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (groupName == null || groupName.trim().isEmpty()) return ApiResponse.error("分组名称不能为空");
        int maxId = dbUtil.getMaxGroupId();
        String newGroupId = "G" + String.format("%03d", maxId + 1);
        boolean ok = dbUtil.addGroup(userId.trim(), newGroupId, groupName.trim(),
                groupColor != null ? groupColor.trim() : "#0078D4");
        if (ok) {
            Map<String, String> res = new HashMap<>();
            res.put("groupId", newGroupId);
            return ApiResponse.success("分组创建成功", res);
        }
        return ApiResponse.error("分组创建失败");
    }

    /** 更新分组名称和颜色 */
    @PutMapping("/update")
    public ApiResponse updateGroup(@RequestBody Map<String, String> data) {
        String groupId = data.get("groupId");
        String groupName = data.get("groupName");
        String groupColor = data.get("groupColor");
        if (groupId == null || groupId.trim().isEmpty()) return ApiResponse.error("分组ID不能为空");
        boolean ok = dbUtil.updateGroup(groupId.trim(),
                groupName != null ? groupName.trim() : "",
                groupColor != null ? groupColor.trim() : "#0078D4");
        return ok ? ApiResponse.success("分组更新成功", null) : ApiResponse.error("分组更新失败");
    }

    /** 删除分组 */
    @DeleteMapping("/delete")
    public ApiResponse deleteGroup(@RequestParam String groupId) {
        if (groupId == null || groupId.trim().isEmpty()) return ApiResponse.error("分组ID不能为空");
        return dbUtil.deleteGroup(groupId.trim()) ? ApiResponse.success("分组删除成功", null) : ApiResponse.error("分组删除失败");
    }

    /** 获取某联系人所属的分组 */
    @GetMapping("/contactGroups")
    public ApiResponse getContactGroups(@RequestParam String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        List<GroupInfo> groups = dbUtil.getContactGroups(ctId.trim());
        return ApiResponse.success(groups);
    }

    /** 设置联系人的分组（全量覆盖） */
    @PutMapping("/setContactGroups")
    public ApiResponse setContactGroups(@RequestBody Map<String, Object> data) {
        String ctId = (String) data.get("ctId");
        @SuppressWarnings("unchecked")
        List<String> groupIds = (List<String>) data.get("groupIds");
        if (ctId == null || ctId.trim().isEmpty()) return ApiResponse.error("联系人ID不能为空");
        boolean ok = dbUtil.setContactGroups(ctId.trim(), groupIds);
        return ok ? ApiResponse.success("分组设置成功", null) : ApiResponse.error("分组设置失败");
    }
}
