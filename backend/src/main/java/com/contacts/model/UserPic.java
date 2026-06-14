package com.contacts.model;

/**
 * 用户图片信息表实体类
 * 对应数据库表 user_pic_info
 */
public class UserPic {
    /** 图片ID（主键） */
    private String picId;
    /** 用户ID（外键） */
    private String userId;
    /** 图片文件名 */
    private String picName;

    public UserPic() {}

    public UserPic(String picId, String userId, String picName) {
        this.picId = picId;
        this.userId = userId;
        this.picName = picName;
    }

    public String getPicId() {
        return picId;
    }

    public void setPicId(String picId) {
        this.picId = picId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPicName() {
        return picName;
    }

    public void setPicName(String picName) {
        this.picName = picName;
    }
}
