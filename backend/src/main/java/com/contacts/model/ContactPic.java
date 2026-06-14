package com.contacts.model;

/**
 * 联系人图片信息表实体类
 * 对应数据库表 contact_pic_info
 */
public class ContactPic {
    /** 图片ID（主键） */
    private String picId;
    /** 联系人ID号码（外键） */
    private String ctId;
    /** 图片名称 */
    private String picName;

    public ContactPic() {}

    public ContactPic(String picId, String ctId, String picName) {
        this.picId = picId;
        this.ctId = ctId;
        this.picName = picName;
    }

    public String getPicId() { return picId; }
    public void setPicId(String picId) { this.picId = picId; }

    public String getCtId() { return ctId; }
    public void setCtId(String ctId) { this.ctId = ctId; }

    public String getPicName() { return picName; }
    public void setPicName(String picName) { this.picName = picName; }
}
