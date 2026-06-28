package com.contacts.model;

import java.util.List;

/**
 * 联系人高级搜索请求体
 * 支持多条件组合查询
 */
public class ContactAdvancedSearchRequest {

    /** 用户ID（必填） */
    private String userId;

    /** 关键词（可选，搜索姓名/电话/邮箱/地址/QQ/微信/邮编） */
    private String keyword;

    /** 性别筛选（可选：男/女） */
    private String gender;

    /** 分组ID列表（可选，多选） */
    private List<String> groupIds;

    /** 分组名称（可选，模糊匹配分组名） */
    private String groupName;

    /** 收藏筛选（可选：1-收藏，0-普通，null-不限） */
    private Integer favorite;

    /** 生日范围-开始（可选，格式：MM-dd 或 yyyy-MM-dd） */
    private String birthStart;

    /** 生日范围-结束（可选，格式：MM-dd 或 yyyy-MM-dd） */
    private String birthEnd;

    /** 联系人状态（可选：0-正常，1-黑名单，默认0） */
    private Integer ctDelete;

    /** 页码（默认1） */
    private int page = 1;

    /** 每页条数（默认10） */
    private int pageSize = 10;

    // ===== Getters & Setters =====

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public List<String> getGroupIds() { return groupIds; }
    public void setGroupIds(List<String> groupIds) { this.groupIds = groupIds; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Integer getFavorite() { return favorite; }
    public void setFavorite(Integer favorite) { this.favorite = favorite; }

    public String getBirthStart() { return birthStart; }
    public void setBirthStart(String birthStart) { this.birthStart = birthStart; }

    public String getBirthEnd() { return birthEnd; }
    public void setBirthEnd(String birthEnd) { this.birthEnd = birthEnd; }

    public Integer getCtDelete() { return ctDelete; }
    public void setCtDelete(Integer ctDelete) { this.ctDelete = ctDelete; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
}
