package com.contacts.controller;

import com.contacts.util.DBUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private DBUtil dbUtil;

    @GetMapping
    public ApiResponse getStats(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");

        Map<String, Object> stats = new LinkedHashMap<>();
        // 正常联系人
        stats.put("activeContacts", dbUtil.getContact(userId, 1, 9999, 0, "ctName", "ASC").size());
        // 黑名单
        stats.put("blockedContacts", dbUtil.getContact(userId, 1, 9999, 1, "ctName", "ASC").size());
        // 待完成事项
        stats.put("pendingMatters", dbUtil.getMatterUser(userId, 0).size());
        // 已完成事项
        stats.put("completedMatters", dbUtil.getMatterUser(userId, 2).size());
        // 已取消事项
        stats.put("cancelledMatters", dbUtil.getMatterUser(userId, 1).size());
        // 收藏联系人
        List<com.contacts.model.Contact> all = dbUtil.getContact(userId, 1, 9999, 0, "ctName", "ASC");
        long favCount = all.stream().filter(c -> c.getCtFavorite() != null && c.getCtFavorite() == 1).count();
        stats.put("favoriteContacts", (int) favCount);
        // 今日事项
        stats.put("todayMatters", getTodayMatters(userId));

        return ApiResponse.success(stats);
    }

    private int getTodayMatters(String userId) {
        // 简单实现：返回今日待完成事项数量
        List<com.contacts.model.Matter> pending = dbUtil.getMatterUser(userId, 0);
        String today = java.time.LocalDate.now().toString();
        return (int) pending.stream().filter(m -> m.getMatterTime() != null && m.getMatterTime().startsWith(today)).count();
    }
}
