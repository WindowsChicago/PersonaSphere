package com.contacts.model;

/**
 * 联系人分组信息表实体类
 * 对应数据库表 group_info
 */
public class GroupInfo {
    /** 分组ID（主键） */
    private String groupId;
    /** 用户ID（外键） */
    private String userId;
    /** 分组名称 */
    private String groupName;
    /** 分组颜色 */
    private String groupColor;
    /** 该分组下的联系人数量 */
    private Integer contactCount;

    public GroupInfo() {}

    public GroupInfo(String groupId, String userId, String groupName, String groupColor) {
        this.groupId = groupId;
        this.userId = userId;
        this.groupName = groupName;
        this.groupColor = groupColor;
    }

    // Getters and Setters
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getGroupColor() { return groupColor; }
    public void setGroupColor(String groupColor) { this.groupColor = groupColor; }

    public Integer getContactCount() { return contactCount; }
    public void setContactCount(Integer contactCount) { this.contactCount = contactCount; }
}
