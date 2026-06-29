package com.contacts.model;

/**
 * 联系人事项信息表实体类
 * 对应数据库表 matter_info
 * matter_delete: 0-待完成, 1-取消, 2-已完成
 * repeat_type: null/none-不重复, daily-每天, weekly-每周, monthly-每月, yearly-每年
 */
public class Matter {
    /** 联系人ID号码（外键） */
    private String ctId;
    /** 事项ID（主键） */
    private String matterId;
    /** 事项时间 */
    private String matterTime;
    /** 事项信息 */
    private String matter;
    /** 事项状态：0-待完成, 1-取消, 2-已完成 */
    private Integer matterDelete;
    /** 联系人姓名（查询结果附加字段） */
    private String ctName;
    /** 重复类型：null/none-不重复, daily-每天, weekly-每周, monthly-每月, yearly-每年 */
    private String repeatType;
    /** 重复结束日期 */
    private String repeatEnd;
    /** 是否为重复规则展开的虚拟实例（仅前端展示用） */
    private boolean recurringInstance;

    public Matter() {}

    public String getCtId() { return ctId; }
    public void setCtId(String ctId) { this.ctId = ctId; }

    public String getMatterId() { return matterId; }
    public void setMatterId(String matterId) { this.matterId = matterId; }

    public String getMatterTime() { return matterTime; }
    public void setMatterTime(String matterTime) { this.matterTime = matterTime; }

    public String getMatter() { return matter; }
    public void setMatter(String matter) { this.matter = matter; }

    public Integer getMatterDelete() { return matterDelete; }
    public void setMatterDelete(Integer matterDelete) { this.matterDelete = matterDelete; }

    public String getCtName() { return ctName; }
    public void setCtName(String ctName) { this.ctName = ctName; }

    public String getRepeatType() { return repeatType; }
    public void setRepeatType(String repeatType) { this.repeatType = repeatType; }

    public String getRepeatEnd() { return repeatEnd; }
    public void setRepeatEnd(String repeatEnd) { this.repeatEnd = repeatEnd; }

    public boolean isRecurringInstance() { return recurringInstance; }
    public void setRecurringInstance(boolean recurringInstance) { this.recurringInstance = recurringInstance; }
}
