package com.contacts.model;

import java.util.List;

/**
 * 联系人信息表实体类
 * 对应数据库表 contact_info
 * ct_delete: 0-正常, 1-屏蔽（黑名单）
 */
public class Contact {
    /** 用户ID号码（外键） */
    private String userId;
    /** 联系人ID号码（主键） */
    private String ctId;
    /** 联系人姓名 */
    private String ctName;
    /** 联系人地址 */
    private String ctAd;
    /** 联系人邮编 */
    private String ctYb;
    /** 联系人QQ */
    private String ctQq;
    /** 联系人微信 */
    private String ctWx;
    /** 联系人邮箱 */
    private String ctEm;
    /** 联系人性别 */
    private String ctMf;
    /** 联系人出生日期 */
    private String ctBirth;
    /** 联系人电话 */
    private String ctPhone;
    /** 联系人状态：0-正常, 1-屏蔽 */
    private Integer ctDelete;
    /** 是否收藏：0-普通, 1-收藏 */
    private Integer ctFavorite;
    /** 最近访问时间（首页最近联系人排序用） */
    private String ctAccessTime;
    /** 联系人头像文件名（来自contact_pic_info表） */
    private String picName;
    /** 联系人头像Base64编码（仅备份导出/还原使用，不持久化） */
    private String picBase64;
    /** 联系人所处分组列表（来自contact_group关联表） */
    private List<GroupInfo> groups;

    public Contact() {}

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCtId() { return ctId; }
    public void setCtId(String ctId) { this.ctId = ctId; }

    public String getCtName() { return ctName; }
    public void setCtName(String ctName) { this.ctName = ctName; }

    public String getCtAd() { return ctAd; }
    public void setCtAd(String ctAd) { this.ctAd = ctAd; }

    public String getCtYb() { return ctYb; }
    public void setCtYb(String ctYb) { this.ctYb = ctYb; }

    public String getCtQq() { return ctQq; }
    public void setCtQq(String ctQq) { this.ctQq = ctQq; }

    public String getCtWx() { return ctWx; }
    public void setCtWx(String ctWx) { this.ctWx = ctWx; }

    public String getCtEm() { return ctEm; }
    public void setCtEm(String ctEm) { this.ctEm = ctEm; }

    public String getCtMf() { return ctMf; }
    public void setCtMf(String ctMf) { this.ctMf = ctMf; }

    public String getCtBirth() { return ctBirth; }
    public void setCtBirth(String ctBirth) { this.ctBirth = ctBirth; }

    public String getCtPhone() { return ctPhone; }
    public void setCtPhone(String ctPhone) { this.ctPhone = ctPhone; }

    public Integer getCtDelete() { return ctDelete; }
    public void setCtDelete(Integer ctDelete) { this.ctDelete = ctDelete; }

    public Integer getCtFavorite() { return ctFavorite; }
    public void setCtFavorite(Integer ctFavorite) { this.ctFavorite = ctFavorite; }

    public String getCtAccessTime() { return ctAccessTime; }
    public void setCtAccessTime(String ctAccessTime) { this.ctAccessTime = ctAccessTime; }

    public String getPicName() { return picName; }
    public void setPicName(String picName) { this.picName = picName; }

    public String getPicBase64() { return picBase64; }
    public void setPicBase64(String picBase64) { this.picBase64 = picBase64; }

    public List<GroupInfo> getGroups() { return groups; }
    public void setGroups(List<GroupInfo> groups) { this.groups = groups; }
}
