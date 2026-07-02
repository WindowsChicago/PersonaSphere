package com.contacts.util;

import com.contacts.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据库访问工具类
 * 封装所有数据库访问功能，提供统一的数据库操作接口
 * 严格按照实习指导书要求实现19个数据库访问方法
 */
@Component
public class DBUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(DBUtil.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private SqlDialect dialect;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 获取数据库连接
     */
    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * 安全关闭数据库资源
     */
    private void closeResources(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            LOGGER.error("关闭ResultSet异常", e);
        }
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            LOGGER.error("关闭PreparedStatement异常", e);
        }
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            LOGGER.error("关闭Connection异常", e);
        }
    }

    // =============================================
    // 1. getUser - 获取用户登录账号密码
    // =============================================
    /**
     * 获取用户登录账号密码
     * @param userId 用户输入的账号
     * @return 当前账号的密码，若不存在返回null
     */
    public String getUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getUser: userId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT user_password FROM user_info WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("user_password");
            }
        } catch (SQLException e) {
            LOGGER.error("getUser查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    // =============================================
    // 2. getUserPic - 获取登录用户头像图片信息
    // =============================================
    /**
     * 获取登录用户头像图片信息
     * @param userId 用户ID
     * @return 用户图片名称，若不存在返回null
     */
    public String getUserPic(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getUserPic: userId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT pic_name FROM user_pic_info WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("pic_name");
            }
        } catch (SQLException e) {
            LOGGER.error("getUserPic查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    // =============================================
    // 3. getTotalContactPage - 获取联系人总页数
    // =============================================
    /**
     * 获取联系人总数
     * @param userId 当前登录用户ID
     * @param ctDelete 联系人状态（0-正常, 1-屏蔽）
     * @return 总条数
     */
    public int getContactCount(String userId, int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getContactCount: userId参数为空");
            return 0;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT COUNT(*) AS total FROM contact_info WHERE user_id = ? AND ct_delete = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, ctDelete);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            LOGGER.error("getContactCount查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    /**
     * 获取当前登录账户中联系人的总页数，服务于分页功能
     * @param userId 当前登录用户ID
     * @param pageSize 每页联系人个数
     * @param ctDelete 联系人状态（0-正常, 1-屏蔽）
     * @return 总页数
     */
    public int getTotalContactPage(String userId, int pageSize, int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getTotalContactPage: userId参数为空");
            return 0;
        }
        // "全部"模式：返回1页
        if (pageSize == -1) return 1;
        if (pageSize <= 0) {
            pageSize = 6;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT COUNT(*) AS total FROM contact_info WHERE user_id = ? AND ct_delete = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, ctDelete);
            rs = ps.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                return (int) Math.ceil((double) total / pageSize);
            }
        } catch (SQLException e) {
            LOGGER.error("getTotalContactPage查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    // =============================================
    // 4. getContact - 获取当前用户所有联系人信息（分页）
    // =============================================
    /**
     * 获取当前用户所有联系人信息（支持分页和排序）
     * @param sortField 排序字段（白名单：ctName, ctMf, ctPhone, ctEm, ctId, ctFavorite）
     * @param sortAsc   ASC/DESC
     */
    public List<Contact> getContact(String userId, int page, int pageSize, int ctDelete, String sortField, String sortAsc) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getContact: userId参数为空");
            return contactList;
        }
        // 排序字段白名单，防SQL注入
        final Set<String> ALLOWED_SORT = new HashSet<>(
            Arrays.asList("ctName", "ctMf", "ctPhone", "ctEm", "ctId", "ctFavorite"));
        if (sortField == null || !ALLOWED_SORT.contains(sortField)) sortField = "ctName";
        if (sortAsc == null || (!"ASC".equalsIgnoreCase(sortAsc) && !"DESC".equalsIgnoreCase(sortAsc))) sortAsc = "ASC";
        // Java字段名 → 数据库列名映射（姓名用GBK拼音排序）
        String dbColumn;
        switch (sortField) {
            case "ctName":     dbColumn = dialect.nameOrderExpr("c"); break;
            case "ctMf":       dbColumn = "c.ct_mf"; break;
            case "ctPhone":    dbColumn = "c.ct_phone"; break;
            case "ctEm":       dbColumn = "c.ct_em"; break;
            case "ctId":       dbColumn = "c.ct_id"; break;
            case "ctFavorite": dbColumn = "c.ct_favorite"; break;
            default:           dbColumn = dialect.nameOrderExpr("c");
        }
        String orderClause = "ORDER BY c.ct_favorite DESC, " + dbColumn + " " + sortAsc;
        if (page < 1) page = 1;
        if (pageSize == -1) {
            // "全部"模式：不分页，查询所有数据
            Connection conn = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            try {
                conn = getConnection();
                String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_favorite, p.pic_name " +
                             "FROM contact_info c " +
                             "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                             "WHERE c.user_id = ? AND c.ct_delete = ? " +
                             orderClause;
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
                rs = ps.executeQuery();
                while (rs.next()) {
                    Contact contact = new Contact();
                    contact.setCtId(rs.getString("ct_id"));
                    contact.setCtName(rs.getString("ct_name"));
                    contact.setCtMf(rs.getString("ct_mf"));
                    contact.setCtPhone(rs.getString("ct_phone"));
                    contact.setCtEm(rs.getString("ct_em"));
                    contact.setCtFavorite(rs.getInt("ct_favorite"));
                    contact.setPicName(rs.getString("pic_name"));
                    contactList.add(contact);
                }
            } catch (SQLException e) {
                LOGGER.error("getContact查询异常, userId: {}", userId, e);
            } finally {
                closeResources(conn, ps, rs);
            }
            return contactList;
        }
        if (pageSize <= 0) pageSize = 6;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            int offset = (page - 1) * pageSize;
            String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_favorite, p.pic_name " +
                         "FROM contact_info c " +
                         "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                         "WHERE c.user_id = ? AND c.ct_delete = ? " +
                         orderClause + " " +
                         dialect.paginate(offset, pageSize);
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, ctDelete);
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contact.setPicName(rs.getString("pic_name"));
                contactList.add(contact);
            }
        } catch (SQLException e) {
            LOGGER.error("getContact查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }

    // =============================================
    // 5. getOneContact - 获取当前联系人详细信息
    // =============================================
    /**
     * 获取当前联系人详细信息
     * @param ctId 联系人ID
     * @param ctDelete 联系人状态
     * @return 联系人详细信息，若不存在返回null
     */
    public Contact getOneContact(String ctId, int ctDelete) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("getOneContact: ctId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT ct_name, ct_mf, ct_em, ct_yb, ct_wx, ct_qq, ct_ad, ct_birth, ct_phone, ct_favorite " +
                         "FROM contact_info WHERE ct_id = ? AND ct_delete = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            ps.setInt(2, ctDelete);
            rs = ps.executeQuery();
            if (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(ctId);
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtYb(rs.getString("ct_yb"));
                contact.setCtWx(rs.getString("ct_wx"));
                contact.setCtQq(rs.getString("ct_qq"));
                contact.setCtAd(rs.getString("ct_ad"));
                contact.setCtBirth(rs.getString("ct_birth"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                return contact;
            }
        } catch (SQLException e) {
            LOGGER.error("getOneContact查询异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    // =============================================
    // 6. getContactPic - 获取当前联系人头像图片信息
    // =============================================
    /**
     * 获取当前联系人头像图片信息
     * @param ctId 联系人ID
     * @return 联系人图片名称，若不存在返回null
     */
    public String getContactPic(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("getContactPic: ctId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT pic_name FROM contact_pic_info WHERE ct_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("pic_name");
            }
        } catch (SQLException e) {
            LOGGER.error("getContactPic查询异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    // =============================================
    // 7. getMaxContactID - 获取数据库中当前最大的联系人ID
    // =============================================
    /**
     * 获取数据库中当前最大的联系人ID，服务于插入新的联系人
     * 新增联系人的ID值应为数据库中当前最大联系人ID加1
     * @return 当前最大联系人ID的数字部分
     */
    public int getMaxContactID() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = dialect.buildMaxIdQuery("contact_info", "ct_id", 2);
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("max_id");
            }
        } catch (SQLException e) {
            LOGGER.error("getMaxContactID查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    // =============================================
    // 8. getMaxContactPicID - 获取数据库中当前最大的联系人图片ID
    // =============================================
    /**
     * 获取数据库中当前最大的联系人图片ID，服务于增加新的联系人图片记录
     * 工作原理与getMaxContactID类似
     * @return 当前最大联系人图片ID的数字部分
     */
    public int getMaxContactPicID() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = dialect.buildMaxIdQuery("contact_pic_info", "pic_id", 2);
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("max_id");
            }
        } catch (SQLException e) {
            LOGGER.error("getMaxContactPicID查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    // =============================================
    // 9. updateContact - 更新联系人信息
    // =============================================
    /**
     * 更新联系人信息
     * @param ctId 联系人ID
     * @param ctName 联系人姓名
     * @param ctMf 性别
     * @param ctEm 邮箱
     * @param ctYb 邮编
     * @param ctWx 微信
     * @param ctQq QQ
     * @param ctAd 地址
     * @param ctBirth 生日
     * @param ctPhone 电话
     * @return 更新是否成功
     */
    public boolean updateContact(String ctId, String ctName, String ctMf, String ctEm,
                                  String ctYb, String ctWx, String ctQq, String ctAd,
                                  String ctBirth, String ctPhone, int ctFavorite) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("updateContact: ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE contact_info SET ct_name = ?, ct_mf = ?, ct_em = ?, ct_yb = ?, " +
                         "ct_wx = ?, ct_qq = ?, ct_ad = ?, ct_birth = ?, ct_phone = ?, ct_favorite = ? WHERE ct_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctName);
            ps.setString(2, ctMf);
            ps.setString(3, ctEm);
            ps.setString(4, ctYb);
            ps.setString(5, ctWx);
            ps.setString(6, ctQq);
            ps.setString(7, ctAd);
            ps.setString(8, ctBirth);
            ps.setString(9, ctPhone);
            ps.setInt(10, ctFavorite);
            ps.setString(11, ctId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("updateContact: ctId={}, 影响行数={}", ctId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateContact更新异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 10. updateContactPic - 更新联系人头像图片信息
    // =============================================
    /**
     * 更新联系人头像图片信息
     * @param ctId 联系人ID
     * @param picId 图片ID
     * @param picName 图片名称
     * @return 更新是否成功
     */
    public boolean updateContactPic(String ctId, String picId, String picName) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("updateContactPic: ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            // 先检查是否存在该联系人的图片记录
            String checkSql = "SELECT COUNT(*) FROM contact_pic_info WHERE ct_id = ?";
            ps = conn.prepareStatement(checkSql);
            ps.setString(1, ctId.trim());
            ResultSet rs = ps.executeQuery();
            boolean exists = false;
            if (rs.next()) {
                exists = rs.getInt(1) > 0;
            }
            rs.close();
            ps.close();

            if (exists) {
                // 更新现有记录
                String updateSql = "UPDATE contact_pic_info SET pic_name = ? WHERE ct_id = ?";
                ps = conn.prepareStatement(updateSql);
                ps.setString(1, picName);
                ps.setString(2, ctId.trim());
            } else {
                // 插入新记录
                String insertSql = "INSERT INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES (?, ?, ?)";
                ps = conn.prepareStatement(insertSql);
                ps.setString(1, picId);
                ps.setString(2, ctId.trim());
                ps.setString(3, picName);
            }
            int rows = ps.executeUpdate();
            LOGGER.info("updateContactPic: ctId={}, picName={}, 影响行数={}", ctId, picName, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateContactPic更新异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 11. addContact - 添加联系人
    // =============================================
    /**
     * 添加联系人
     * @param userId 用户ID
     * @param ctId 联系人ID
     * @param ctName 联系人姓名
     * @param ctMf 性别
     * @param ctEm 邮箱
     * @param ctYb 邮编
     * @param ctWx 微信
     * @param ctQq QQ
     * @param ctAd 地址
     * @param ctBirth 生日
     * @param ctPhone 电话
     * @return 添加是否成功
     */
    public boolean addContact(String userId, String ctId, String ctName, String ctMf, String ctEm,
                               String ctYb, String ctWx, String ctQq, String ctAd,
                               String ctBirth, String ctPhone, int ctFavorite) {
        if (userId == null || userId.trim().isEmpty() || ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("addContact: userId或ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            ps.setString(2, userId.trim());
            ps.setString(3, ctName);
            ps.setString(4, ctAd);
            ps.setString(5, ctYb);
            ps.setString(6, ctQq);
            ps.setString(7, ctWx);
            ps.setString(8, ctEm);
            ps.setString(9, ctMf);
            ps.setString(10, ctBirth);
            ps.setString(11, ctPhone);
            ps.setInt(12, ctFavorite);
            int rows = ps.executeUpdate();
            LOGGER.info("addContact: ctId={}, ctName={}, 影响行数={}", ctId, ctName, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("addContact插入异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 12. addContactPic - 添加联系人头像图片
    // =============================================
    /**
     * 添加联系人头像图片
     * @param ctId 联系人ID
     * @param picId 图片ID
     * @param picName 图片名称
     * @return 添加是否成功
     */
    public boolean addContactPic(String ctId, String picId, String picName) {
        if (ctId == null || ctId.trim().isEmpty() || picId == null || picId.trim().isEmpty()) {
            LOGGER.warn("addContactPic: ctId或picId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES (?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, picId.trim());
            ps.setString(2, ctId.trim());
            ps.setString(3, picName);
            int rows = ps.executeUpdate();
            LOGGER.info("addContactPic: picId={}, ctId={}, 影响行数={}", picId, ctId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("addContactPic插入异常, picId: {}", picId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 13. deleteContact - 联系人放入黑名单（屏蔽）
    // =============================================
    /**
     * 联系人放入黑名单（将ct_delete设为1）
     * @param ctId 联系人ID
     * @return 操作是否成功
     */
    public boolean deleteContact(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("deleteContact: ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE contact_info SET ct_delete = 1 WHERE ct_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("deleteContact: ctId={}, 影响行数={}", ctId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("deleteContact更新异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 14. cancelDeleteContact - 恢复黑名单联系人
    // =============================================
    /**
     * 恢复黑名单联系人（将ct_delete设为0）
     * @param ctId 联系人ID
     * @return 操作是否成功
     */
    public boolean cancelDeleteContact(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("cancelDeleteContact: ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE contact_info SET ct_delete = 0 WHERE ct_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("cancelDeleteContact: ctId={}, 影响行数={}", ctId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("cancelDeleteContact更新异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 15. getMatterUser - 获取当前用户所有事项
    // =============================================
    /**
     * 获取当前用户所有事项
     * @param userId 用户ID
     * @param matterDelete 事项状态（0-待完成, 1-取消, 2-已完成）
     * @return 事项列表，包含事项联系人、事项时间、事项内容
     */
    public List<Matter> getMatterUser(String userId, int matterDelete) {
        List<Matter> matterList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getMatterUser: userId参数为空");
            return matterList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m " +
                         "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE c.user_id = ? AND m.matter_delete = ? " +
                         "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, matterDelete);
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setCtName(rs.getString("ct_name"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("getMatterUser查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return matterList;
    }

    /**
     * 获取当前用户所有事项（不限状态），用于 Spotlight 搜索
     * @param userId 用户ID
     * @return 事项列表
     */
    public List<Matter> getMatterUserAll(String userId) {
        List<Matter> matterList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return matterList;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m " +
                         "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE c.user_id = ? " +
                         "ORDER BY m.matter_delete ASC, m.matter_time";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setCtName(rs.getString("ct_name"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("getMatterUserAll查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return matterList;
    }

    /**
     * 全字段搜索事项（内容/联系人姓名/时间/重复类型/重复结束日期），空关键词返回全部
     */
    public List<Matter> searchMatter(String userId, String keyword) {
        List<Matter> matterList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return matterList;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
            String sql;
            if (hasKeyword) {
                String safeKeyword = keyword.trim();
                if (safeKeyword.length() > 200) safeKeyword = safeKeyword.substring(0, 200);
                sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                      "FROM matter_info m " +
                      "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                      "WHERE c.user_id = ? " +
                      "AND (m.matter LIKE ? OR c.ct_name LIKE ? OR m.matter_time LIKE ? OR m.repeat_type LIKE ? OR m.repeat_end LIKE ?) " +
                      "ORDER BY m.matter_delete ASC, m.matter_time";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                String pattern = "%" + safeKeyword + "%";
                for (int i = 2; i <= 6; i++) {
                    ps.setString(i, pattern);
                }
            } else {
                sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                      "FROM matter_info m " +
                      "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                      "WHERE c.user_id = ? " +
                      "ORDER BY m.matter_delete ASC, m.matter_time";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setCtName(rs.getString("ct_name"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("searchMatter查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return matterList;
    }

    // =============================================
    // 16. getMatterContact - 获取当前联系人所有事项
    // =============================================
    /**
     * 获取当前联系人所有事项
     * @param ctId 联系人ID
     * @param matterDelete 事项状态（0-待完成, 1-取消, 2-已完成）
     * @return 事项列表，包含事项联系人、事项时间、事项内容
     */
    public List<Matter> getMatterContact(String ctId, int matterDelete) {
        List<Matter> matterList = new ArrayList<>();
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("getMatterContact: ctId参数为空");
            return matterList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m " +
                         "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE m.ct_id = ? AND m.matter_delete = ? " +
                         "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            ps.setInt(2, matterDelete);
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setCtName(rs.getString("ct_name"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("getMatterContact查询异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return matterList;
    }

    // =============================================
    // 17. deleteMatter - 删除当前事项
    // =============================================
    /**
     * 删除当前事项（将matter_delete设为1，即取消状态）
     * @param matterId 事项ID
     * @return 操作是否成功
     */
    public boolean deleteMatter(String matterId) {
        if (matterId == null || matterId.trim().isEmpty()) {
            LOGGER.warn("deleteMatter: matterId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE matter_info SET matter_delete = 1 WHERE matter_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, matterId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("deleteMatter: matterId={}, 影响行数={}", matterId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("deleteMatter更新异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 18. addMatter - 添加事项
    // =============================================
    /**
     * 添加事项
     * @param matterId 事项ID
     * @param matterTime 事项时间
     * @param matter 事项内容
     * @param ctId 联系人ID
     * @return 添加是否成功
     */
    public boolean addMatter(String matterId, String matterTime, String matter, String ctId) {
        return addMatter(matterId, matterTime, matter, ctId, null, null);
    }

    public boolean addMatter(String matterId, String matterTime, String matter, String ctId, String repeatType, String repeatEnd) {
        if (matterId == null || matterId.trim().isEmpty() || ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("addMatter: matterId或ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete, repeat_type, repeat_end) VALUES (?, ?, ?, ?, 0, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, matterId.trim());
            ps.setString(2, ctId.trim());
            ps.setString(3, matterTime);
            ps.setString(4, matter);
            if (repeatType != null && !repeatType.trim().isEmpty() && !"none".equals(repeatType)) {
                ps.setString(5, repeatType.trim());
                ps.setString(6, repeatEnd != null && !repeatEnd.trim().isEmpty() ? repeatEnd.trim() : null);
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
                ps.setNull(6, java.sql.Types.DATE);
            }
            int rows = ps.executeUpdate();
            LOGGER.info("addMatter: matterId={}, ctId={}, repeatType={}, 影响行数={}", matterId, ctId, repeatType, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("addMatter插入异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 19. getMaxMatterID - 获取数据库中当前最大的事项ID
    // =============================================
    /**
     * 获取数据库中当前最大的事项ID，服务于新增新的事项
     * @return 当前最大事项ID的数字部分
     */
    public int getMaxMatterID() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = dialect.buildMaxIdQuery("matter_info", "matter_id", 1);
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("max_id");
            }
        } catch (SQLException e) {
            LOGGER.error("getMaxMatterID查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    // =============================================
    // 扩展方法：搜索联系人
    // =============================================
    /**
     * 搜索联系人（全字段模糊匹配：姓名/电话/邮箱/地址/QQ/微信/邮编/生日）
     * 如果 keyword 为空，返回该用户指定状态的所有联系人
     * @param userId 用户ID
     * @param keyword 搜索关键词
     * @param ctDelete 联系人状态
     * @return 匹配的联系人列表
     */
    public List<Contact> searchContact(String userId, String keyword, int ctDelete) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            return contactList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql;
            boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
            if (hasKeyword) {
                String safeKeyword = keyword.trim();
                if (safeKeyword.length() > 200) safeKeyword = safeKeyword.substring(0, 200);
                sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_ad, " +
                      "c.ct_qq, c.ct_wx, c.ct_yb, c.ct_birth, c.ct_favorite, p.pic_name " +
                      "FROM contact_info c " +
                      "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                      "WHERE c.user_id = ? AND c.ct_delete = ? " +
                      "AND (c.ct_name LIKE ? OR c.ct_phone LIKE ? OR c.ct_em LIKE ? " +
                      "OR c.ct_ad LIKE ? OR c.ct_qq LIKE ? OR c.ct_wx LIKE ? " +
                      "OR c.ct_yb LIKE ? OR c.ct_birth LIKE ?) " +
                      "ORDER BY c.ct_favorite DESC, c.ct_id";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
                String pattern = "%" + safeKeyword + "%";
                for (int i = 3; i <= 10; i++) {
                    ps.setString(i, pattern);
                }
            } else {
                sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_ad, " +
                      "c.ct_qq, c.ct_wx, c.ct_yb, c.ct_birth, c.ct_favorite, p.pic_name " +
                      "FROM contact_info c " +
                      "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                      "WHERE c.user_id = ? AND c.ct_delete = ? " +
                      "ORDER BY c.ct_favorite DESC, c.ct_id";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtAd(rs.getString("ct_ad"));
                contact.setCtQq(rs.getString("ct_qq"));
                contact.setCtWx(rs.getString("ct_wx"));
                contact.setCtYb(rs.getString("ct_yb"));
                contact.setCtBirth(rs.getString("ct_birth"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contact.setPicName(rs.getString("pic_name"));
                contactList.add(contact);
            }
        } catch (SQLException e) {
            LOGGER.error("searchContact查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }

    // =============================================
    // 高级搜索：多条件组合查询（姓名+性别+分组+收藏+生日范围）
    // =============================================

    /**
     * 多条件组合搜索联系人
     * 支持：关键词、性别、分组ID列表、收藏状态、生日范围
     * 返回结果同时附带分组信息
     */
    public List<Contact> advancedSearchContact(ContactAdvancedSearchRequest req) {
        List<Contact> contactList = new ArrayList<>();
        if (req.getUserId() == null || req.getUserId().trim().isEmpty()) {
            return contactList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT DISTINCT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_ad, ")
               .append("c.ct_qq, c.ct_wx, c.ct_yb, c.ct_birth, c.ct_favorite, p.pic_name ")
               .append("FROM contact_info c ")
               .append("LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id ")
               .append("LEFT JOIN contact_group cg ON c.ct_id = cg.ct_id ")
               .append("WHERE c.user_id = ? AND c.ct_delete = ? ");

            List<Object> params = new ArrayList<>();
            params.add(req.getUserId().trim());
            params.add(req.getCtDelete() != null ? req.getCtDelete() : 0);

            // 关键词搜索（多字段 LIKE），限制最大长度防止性能问题
            String keyword = req.getKeyword();
            if (keyword != null && !keyword.trim().isEmpty()) {
                String trimmedKeyword = keyword.trim();
                if (trimmedKeyword.length() > 200) {
                    trimmedKeyword = trimmedKeyword.substring(0, 200);
                }
                sql.append("AND (c.ct_name LIKE ? OR c.ct_phone LIKE ? OR c.ct_em LIKE ? ")
                   .append("OR c.ct_ad LIKE ? OR c.ct_qq LIKE ? OR c.ct_wx LIKE ? ")
                   .append("OR c.ct_yb LIKE ?) ");
                String pattern = "%" + trimmedKeyword + "%";
                for (int i = 0; i < 7; i++) {
                    params.add(pattern);
                }
            }

            // 性别筛选
            String gender = req.getGender();
            if (gender != null && !gender.trim().isEmpty()) {
                sql.append("AND c.ct_mf = ? ");
                params.add(gender.trim());
            }

            // 分组筛选（多选，按分组ID）
            List<String> groupIds = req.getGroupIds();
            if (groupIds != null && !groupIds.isEmpty()) {
                sql.append("AND cg.group_id IN (");
                for (int i = 0; i < groupIds.size(); i++) {
                    sql.append(i > 0 ? ",?" : "?");
                    params.add(groupIds.get(i).trim());
                }
                sql.append(") ");
            }

            // 分组名称模糊搜索（需要额外 JOIN group_info）
            String groupName = req.getGroupName();
            if (groupName != null && !groupName.trim().isEmpty()) {
                sql.append("AND c.ct_id IN (SELECT cg2.ct_id FROM contact_group cg2 ")
                   .append("INNER JOIN group_info g ON cg2.group_id = g.group_id ")
                   .append("WHERE g.group_name LIKE ?) ");
                params.add("%" + groupName.trim() + "%");
            }

            // 收藏筛选
            Integer favorite = req.getFavorite();
            if (favorite != null) {
                sql.append("AND c.ct_favorite = ? ");
                params.add(favorite);
            }

            // 生日范围筛选（支持 MM-dd 格式比较，跨年兼容）
            String birthStart = req.getBirthStart();
            String birthEnd = req.getBirthEnd();
            if (birthStart != null && !birthStart.trim().isEmpty()
                    && birthEnd != null && !birthEnd.trim().isEmpty()) {
                sql.append("AND (");
                if (dialect.isMySql()) {
                    sql.append("DATE_FORMAT(c.ct_birth, '%m-%d') >= ? AND DATE_FORMAT(c.ct_birth, '%m-%d') <= ?");
                } else {
                    sql.append("SUBSTRING(c.ct_birth, 6, 5) >= ? AND SUBSTRING(c.ct_birth, 6, 5) <= ?");
                }
                sql.append(") ");
                params.add(birthStart.trim());
                params.add(birthEnd.trim());
            }

            sql.append("ORDER BY c.ct_favorite DESC, c.ct_id ");

            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                Object val = params.get(i);
                if (val instanceof String) {
                    ps.setString(i + 1, (String) val);
                } else if (val instanceof Integer) {
                    ps.setInt(i + 1, (Integer) val);
                }
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtAd(rs.getString("ct_ad"));
                contact.setCtQq(rs.getString("ct_qq"));
                contact.setCtWx(rs.getString("ct_wx"));
                contact.setCtYb(rs.getString("ct_yb"));
                contact.setCtBirth(rs.getString("ct_birth"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contact.setPicName(rs.getString("pic_name"));
                contactList.add(contact);
            }
        } catch (SQLException e) {
            LOGGER.error("advancedSearchContact查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }

        // 批量加载分组信息（避免 N+1 查询）
        if (!contactList.isEmpty()) {
            List<String> ctIds = new ArrayList<>();
            for (Contact contact : contactList) {
                ctIds.add(contact.getCtId());
            }
            Map<String, List<GroupInfo>> groupsMap = getContactGroupsBatch(ctIds);
            for (Contact contact : contactList) {
                List<GroupInfo> groups = groupsMap.get(contact.getCtId());
                contact.setGroups(groups != null ? groups : new ArrayList<>());
            }
        }

        return contactList;
    }

    // =============================================
    // 20. checkDuplicateContact - 检测同名/同电话联系人
    // =============================================
    /**
     * 检测当前用户下是否存在同名或同电话的联系人
     * @param userId 用户ID
     * @param ctName 联系人姓名（可选）
     * @param ctPhone 联系人电话（可选）
     * @param excludeCtId 排除的联系人ID（编辑时用，可为null）
     * @return 匹配的联系人列表（仅含ctId/ctName/ctPhone）
     */
    public List<Contact> checkDuplicateContact(String userId, String ctName, String ctPhone, String excludeCtId) {
        List<Contact> duplicateList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return duplicateList;
        if ((ctName == null || ctName.trim().isEmpty()) && (ctPhone == null || ctPhone.trim().isEmpty())) {
            return duplicateList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT ct_id, ct_name, ct_phone FROM contact_info " +
                "WHERE user_id = ? AND ct_delete = 0 AND (");
            List<String> conditions = new ArrayList<>();
            if (ctName != null && !ctName.trim().isEmpty()) {
                conditions.add("ct_name = ?");
            }
            if (ctPhone != null && !ctPhone.trim().isEmpty()) {
                conditions.add("ct_phone = ?");
            }
            sql.append(String.join(" OR ", conditions));
            sql.append(")");
            if (excludeCtId != null && !excludeCtId.trim().isEmpty()) {
                sql.append(" AND ct_id <> ?");
            }
            ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            ps.setString(idx++, userId.trim());
            if (ctName != null && !ctName.trim().isEmpty()) {
                ps.setString(idx++, ctName.trim());
            }
            if (ctPhone != null && !ctPhone.trim().isEmpty()) {
                ps.setString(idx++, ctPhone.trim());
            }
            if (excludeCtId != null && !excludeCtId.trim().isEmpty()) {
                ps.setString(idx, excludeCtId.trim());
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact c = new Contact();
                c.setCtId(rs.getString("ct_id"));
                c.setCtName(rs.getString("ct_name"));
                c.setCtPhone(rs.getString("ct_phone"));
                duplicateList.add(c);
            }
        } catch (SQLException e) {
            LOGGER.error("checkDuplicateContact查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return duplicateList;
    }

    // =============================================
    // 扩展方法：获取联系人总数（用于搜索后分页）
    // =============================================
    /**
     * 获取搜索后联系人的总页数
     */
    public int getSearchTotalPage(String userId, String keyword, int pageSize, int ctDelete) {
        if (userId == null || userId.trim().isEmpty()) {
            return 0;
        }
        if (pageSize <= 0) pageSize = 6;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql;
            boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
            if (hasKeyword) {
                sql = "SELECT COUNT(*) AS total FROM contact_info " +
                      "WHERE user_id = ? AND ct_delete = ? " +
                      "AND (ct_name LIKE ? OR ct_phone LIKE ? OR ct_em LIKE ? " +
                      "OR ct_ad LIKE ? OR ct_qq LIKE ? OR ct_wx LIKE ? " +
                      "OR ct_yb LIKE ? OR ct_birth LIKE ?)";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
                String pattern = "%" + keyword.trim() + "%";
                for (int i = 3; i <= 10; i++) {
                    ps.setString(i, pattern);
                }
            } else {
                sql = "SELECT COUNT(*) AS total FROM contact_info " +
                      "WHERE user_id = ? AND ct_delete = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                return (int) Math.ceil((double) total / pageSize);
            }
        } catch (SQLException e) {
            LOGGER.error("getSearchTotalPage查询异常", e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return 0;
    }

    // =============================================
    // 扩展方法：更新事项状态
    // =============================================
    /**
     * 更新事项状态
     * @param matterId 事项ID
     * @param status 状态值（0-待完成, 1-取消, 2-已完成）
     * @return 操作是否成功
     */
    public boolean updateMatterStatus(String matterId, int status) {
        if (matterId == null || matterId.trim().isEmpty()) {
            LOGGER.warn("updateMatterStatus: matterId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE matter_info SET matter_delete = ? WHERE matter_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setString(2, matterId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("updateMatterStatus: matterId={}, status={}, 影响行数={}", matterId, status, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateMatterStatus更新异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 扩展方法：根据ID获取单个事项详情
    // =============================================
    /**
     * 根据事项ID获取事项详情（含联系人姓名）
     * @param matterId 事项ID
     * @return 事项对象，不存在则返回null
     */
    public Matter getMatterById(String matterId) {
        if (matterId == null || matterId.trim().isEmpty()) {
            LOGGER.warn("getMatterById: matterId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m " +
                         "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE m.matter_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, matterId.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setCtName(rs.getString("ct_name"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                return matter;
            }
        } catch (SQLException e) {
            LOGGER.error("getMatterById查询异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    // =============================================
    // 扩展方法：更新事项内容、时间和关联联系人
    // =============================================
    /**
     * 更新事项的内容、时间和关联联系人
     * @param matterId 事项ID
     * @param ctId 联系人ID
     * @param matterTime 事项时间
     * @param matter 事项内容
     * @return 操作是否成功
     */
    public boolean updateMatter(String matterId, String ctId, String matterTime, String matter) {
        return updateMatter(matterId, ctId, matterTime, matter, null, null);
    }

    public boolean updateMatter(String matterId, String ctId, String matterTime, String matter, String repeatType, String repeatEnd) {
        if (matterId == null || matterId.trim().isEmpty()) {
            LOGGER.warn("updateMatter: matterId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE matter_info SET ct_id = ?, matter_time = ?, matter = ?, repeat_type = ?, repeat_end = ? WHERE matter_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId != null ? ctId.trim() : null);
            ps.setString(2, matterTime != null ? matterTime.trim() : null);
            ps.setString(3, matter != null ? matter.trim() : null);
            if (repeatType != null && !repeatType.trim().isEmpty() && !"none".equals(repeatType)) {
                ps.setString(4, repeatType.trim());
                ps.setString(5, repeatEnd != null && !repeatEnd.trim().isEmpty() ? repeatEnd.trim() : null);
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
                ps.setNull(5, java.sql.Types.DATE);
            }
            ps.setString(6, matterId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("updateMatter: matterId={}, 影响行数={}", matterId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateMatter更新异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 日历视图：获取某月所有事项
    // =============================================
    /**
     * 获取指定用户某年某月的所有事项（含联系人姓名），用于日历展示
     * 自动展开重复事项（daily/weekly/monthly/yearly），生成虚拟实例
     * @param userId 用户ID
     * @param year 年份
     * @param month 月份（1-12）
     * @return 当月事项列表（含展开的重复事项虚拟实例）
     */
    public List<Matter> getMattersByMonth(String userId, int year, int month) {
        List<Matter> matterList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return matterList;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String prefix = String.format("%04d-%02d", year, month);
            String firstDay = prefix + "-01";
            String lastDay = prefix + "-" + String.format("%02d", getDaysInMonth(year, month));

            // ── 1. 查询当月原始事项（matter_time 在本月） ──
            String sql1 = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                          "FROM matter_info m " +
                          "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                          "WHERE c.user_id = ? AND m.matter_time LIKE ? " +
                          "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql1);
            ps.setString(1, userId.trim());
            ps.setString(2, prefix + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = mapMatter(rs);
                matterList.add(matter);
            }
            closeResources(null, ps, rs);

            // ── 2. 查询当月之前开始、在本月仍有重复的事项 ──
            String sql2 = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, c.ct_name, m.repeat_type, m.repeat_end " +
                          "FROM matter_info m " +
                          "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                          "WHERE c.user_id = ? " +
                          "  AND m.repeat_type IS NOT NULL AND m.repeat_type != '' AND m.repeat_type != 'none' " +
                          "  AND (m.repeat_end IS NULL OR m.repeat_end >= ?) " +
                          "  AND m.matter_time < ? " +
                          "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql2);
            ps.setString(1, userId.trim());
            ps.setString(2, firstDay);
            ps.setString(3, firstDay);
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = mapMatter(rs);
                // 避免与第一批次重复（理论上不会，因为 matter_time < firstDay）
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("getMattersByMonth查询异常, userId: {}, year: {}, month: {}", userId, year, month, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        // ── 3. 展开重复事项，生成当月虚拟实例 ──
        return expandRecurringMatters(matterList, year, month);
    }

    /** 从 ResultSet 映射 Matter 对象 */
    private Matter mapMatter(ResultSet rs) throws SQLException {
        Matter matter = new Matter();
        matter.setMatterId(rs.getString("matter_id"));
        matter.setCtId(rs.getString("ct_id"));
        matter.setMatterTime(rs.getString("matter_time"));
        matter.setMatter(rs.getString("matter"));
        matter.setMatterDelete(rs.getInt("matter_delete"));
        matter.setCtName(rs.getString("ct_name"));
        matter.setRepeatType(rs.getString("repeat_type"));
        matter.setRepeatEnd(rs.getString("repeat_end"));
        return matter;
    }

    /** 获取某月天数 */
    private int getDaysInMonth(int year, int month) {
        switch (month) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12: return 31;
            case 4: case 6: case 9: case 11: return 30;
            case 2: return (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) ? 29 : 28;
            default: return 30;
        }
    }

    /**
     * 展开重复事项：对有 repeatType 的事项生成当月所有重复日期的虚拟实例
     */
    private List<Matter> expandRecurringMatters(List<Matter> matters, int year, int month) {
        List<Matter> result = new ArrayList<>();
        LocalDate monthStart = LocalDate.of(year, month, 1);
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

        for (Matter m : matters) {
            // 保留原始事项
            result.add(m);

            String repeatType = m.getRepeatType();
            if (repeatType == null || repeatType.isEmpty() || "none".equals(repeatType)) continue;
            if (m.getMatterTime() == null || m.getMatterTime().length() < 10) continue;

            LocalDate startDate;
            try {
                startDate = LocalDate.parse(m.getMatterTime().substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (Exception e) {
                continue;
            }

            LocalDate repeatEndDate = null;
            if (m.getRepeatEnd() != null && !m.getRepeatEnd().trim().isEmpty()) {
                try {
                    String re = m.getRepeatEnd().trim();
                    repeatEndDate = LocalDate.parse(re.length() >= 10 ? re.substring(0, 10) : re, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } catch (Exception e) {
                    // ignore
                }
            }

            // 如果原始日期在月末之后则跳过（还不需要显示）
            if (startDate.isAfter(monthEnd)) continue;
            // 如果重复结束日在月初之前则跳过（已过期）
            if (repeatEndDate != null && repeatEndDate.isBefore(monthStart)) continue;

            String timePart = m.getMatterTime().length() >= 11 ? m.getMatterTime().substring(11) : "00:00:00";

            // 根据 repeatType 生成当月所有匹配日期
            List<LocalDate> recurDates = generateRecurDates(startDate, repeatType, repeatEndDate, monthStart, monthEnd);

            for (LocalDate rd : recurDates) {
                if (rd.equals(startDate)) continue; // 原始日期已存在，跳过

                Matter v = new Matter();
                v.setMatterId(m.getMatterId());
                v.setCtId(m.getCtId());
                v.setMatter(m.getMatter());
                v.setMatterDelete(m.getMatterDelete());
                v.setCtName(m.getCtName());
                v.setRepeatType(m.getRepeatType());
                v.setRepeatEnd(m.getRepeatEnd());
                v.setMatterTime(rd.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " " + timePart);
                v.setRecurringInstance(true);
                result.add(v);
            }
        }
        return result;
    }

    /**
     * 根据重复类型生成某月内所有匹配的重复日期
     */
    private List<LocalDate> generateRecurDates(LocalDate startDate, String repeatType,
                                                LocalDate repeatEndDate, LocalDate monthStart, LocalDate monthEnd) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate effectiveEnd = (repeatEndDate != null && repeatEndDate.isBefore(monthEnd)) ? repeatEndDate : monthEnd;
        // 从 startDate 和 monthStart 中取较晚者作为起始
        LocalDate cursor = startDate.isAfter(monthStart) ? startDate : monthStart;
        int maxIterations = 500; // 安全上限

        switch (repeatType) {
            case "daily":
                while (!cursor.isAfter(effectiveEnd) && maxIterations-- > 0) {
                    dates.add(cursor);
                    cursor = cursor.plusDays(1);
                }
                break;
            case "weekly":
                while (!cursor.isAfter(effectiveEnd) && maxIterations-- > 0) {
                    dates.add(cursor);
                    cursor = cursor.plusWeeks(1);
                }
                break;
            case "monthly":
                while (!cursor.isAfter(effectiveEnd) && maxIterations-- > 0) {
                    dates.add(cursor);
                    cursor = cursor.plusMonths(1);
                }
                break;
            case "yearly":
                while (!cursor.isAfter(effectiveEnd) && maxIterations-- > 0) {
                    dates.add(cursor);
                    cursor = cursor.plusYears(1);
                }
                break;
            default:
                dates.add(startDate);
        }
        return dates;
    }

    // =============================================
    // 日历视图：拖拽更新事项时间
    // =============================================
    /**
     * 仅更新事项的时间字段（用于日历拖拽调整）
     * @param matterId 事项ID
     * @param newTime 新的事项时间 (YYYY-MM-DD HH:MM:SS)
     * @return 操作是否成功
     */
    public boolean updateMatterTime(String matterId, String newTime) {
        if (matterId == null || matterId.trim().isEmpty()) {
            LOGGER.warn("updateMatterTime: matterId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE matter_info SET matter_time = ? WHERE matter_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, newTime != null ? newTime.trim() : null);
            ps.setString(2, matterId.trim());
            int rows = ps.executeUpdate();
            LOGGER.info("updateMatterTime: matterId={}, newTime={}, 影响行数={}", matterId, newTime, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateMatterTime更新异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 扩展：注册新用户
    // =============================================
    /** 注册新用户（密码使用 BCrypt 加密存储） */
    public boolean addUser(String userId, String password) {
        if (userId == null || userId.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            LOGGER.warn("addUser: 参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO user_info (user_id, user_password) VALUES (?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            // 使用 BCrypt 对密码进行加密存储
            ps.setString(2, passwordEncoder.encode(password.trim()));
            int rows = ps.executeUpdate();
            LOGGER.info("addUser: userId={}, 影响行数={}", userId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("addUser插入异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 扩展：更新/设置用户头像
    // =============================================
    /** 更新用户头像（存在则UPDATE，不存在则INSERT） */
    public boolean updateUserPic(String userId, String picName) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("updateUserPic: userId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String checkSql = "SELECT COUNT(*) FROM user_pic_info WHERE user_id = ?";
            ps = conn.prepareStatement(checkSql);
            ps.setString(1, userId.trim());
            ResultSet rs = ps.executeQuery();
            boolean exists = false;
            if (rs.next()) { exists = rs.getInt(1) > 0; }
            rs.close();
            ps.close();

            if (exists) {
                String updateSql = "UPDATE user_pic_info SET pic_name = ? WHERE user_id = ?";
                ps = conn.prepareStatement(updateSql);
                ps.setString(1, picName);
                ps.setString(2, userId.trim());
            } else {
                String insertSql = "INSERT INTO user_pic_info (pic_id, user_id, pic_name) VALUES (?, ?, ?)";
                ps = conn.prepareStatement(insertSql);
                ps.setString(1, "UP" + String.format("%03d", System.currentTimeMillis() % 1000));
                ps.setString(2, userId.trim());
                ps.setString(3, picName);
            }
            int rows = ps.executeUpdate();
            LOGGER.info("updateUserPic: userId={}, picName={}, 影响行数={}", userId, picName, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateUserPic异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /** 获取即将到期的事项（24小时内，待完成状态） */
    public List<Matter> getUpcomingMatters(String userId) {
        List<Matter> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return list;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, c.ct_name, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE c.user_id = ? AND m.matter_delete = 0 " +
                         "AND m.matter_time BETWEEN " + dialect.currentTimestamp() + " AND " + dialect.dateAddDays(dialect.currentTimestamp(), 7) + " " +
                         "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter m = new Matter();
                m.setMatterId(rs.getString("matter_id"));
                m.setCtId(rs.getString("ct_id"));
                m.setMatterTime(rs.getString("matter_time"));
                m.setMatter(rs.getString("matter"));
                m.setCtName(rs.getString("ct_name"));
                m.setRepeatType(rs.getString("repeat_type"));
                m.setRepeatEnd(rs.getString("repeat_end"));
                list.add(m);
            }
        } catch (SQLException e) { LOGGER.error("getUpcomingMatters异常", e); }
        finally { closeResources(conn, ps, rs); }
        return list;
    }

    /** 收藏联系人 */
    public boolean favoriteContact(String ctId) { return setFavorite(ctId, 1); }
    /** 取消收藏 */
    public boolean unfavoriteContact(String ctId) { return setFavorite(ctId, 0); }
    /** 批量收藏/取消收藏 */
    public int batchFavorite(List<String> ctIds, boolean favorite) {
        int count = 0;
        for (String ctId : ctIds) {
            if (setFavorite(ctId.trim(), favorite ? 1 : 0)) count++;
        }
        return count;
    }
    private boolean setFavorite(String ctId, int val) {
        if (ctId == null || ctId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("UPDATE contact_info SET ct_favorite = ? WHERE ct_id = ?");
            ps.setInt(1, val); ps.setString(2, ctId.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOGGER.error("setFavorite异常", e); }
        finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 永久删除联系人（含图片和事项） */
    public boolean hardDeleteContact(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            // 删除联系人-分组关联
            ps = conn.prepareStatement("DELETE FROM contact_group WHERE ct_id = ?");
            ps.setString(1, ctId.trim()); ps.executeUpdate(); ps.close();
            // 删除事项
            ps = conn.prepareStatement("DELETE FROM matter_info WHERE ct_id = ?");
            ps.setString(1, ctId.trim()); ps.executeUpdate(); ps.close();
            // 删除联系人图片
            ps = conn.prepareStatement("DELETE FROM contact_pic_info WHERE ct_id = ?");
            ps.setString(1, ctId.trim()); ps.executeUpdate(); ps.close();
            // 删除联系人
            ps = conn.prepareStatement("DELETE FROM contact_info WHERE ct_id = ?");
            ps.setString(1, ctId.trim());
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            LOGGER.error("hardDeleteContact异常", e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 永久删除事项 */
    public boolean hardDeleteMatter(String matterId) {
        if (matterId == null || matterId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("DELETE FROM matter_info WHERE matter_id = ?");
            ps.setString(1, matterId.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOGGER.error("hardDeleteMatter异常", e); }
        finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 注销用户（删除用户及其全部数据） */
    public boolean deleteUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            // 删除用户的所有事项
            ps = conn.prepareStatement("DELETE FROM matter_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除联系人-分组关联
            ps = conn.prepareStatement("DELETE FROM contact_group WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除联系人图片
            ps = conn.prepareStatement("DELETE FROM contact_pic_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除联系人
            ps = conn.prepareStatement("DELETE FROM contact_info WHERE user_id = ?");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除用户的分组
            ps = conn.prepareStatement("DELETE FROM group_info WHERE user_id = ?");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除用户图片
            ps = conn.prepareStatement("DELETE FROM user_pic_info WHERE user_id = ?");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除用户设置
            ps = conn.prepareStatement("DELETE FROM user_settings WHERE user_id = ?");
            ps.setString(1, userId.trim()); ps.executeUpdate(); ps.close();
            // 删除用户
            ps = conn.prepareStatement("DELETE FROM user_info WHERE user_id = ?");
            ps.setString(1, userId.trim());
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            LOGGER.error("deleteUser异常", e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 重置用户头像（删除pic记录） */
    public boolean resetUserPic(String userId) {
        if (userId == null || userId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("DELETE FROM user_pic_info WHERE user_id = ?");
            ps.setString(1, userId.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.error("resetUserPic异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 重置联系人头像 */
    public boolean resetContactPic(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("DELETE FROM contact_pic_info WHERE ct_id = ?");
            ps.setString(1, ctId.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.error("resetContactPic异常, ctId: {}", ctId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /** 获取用户全部正常联系人完整信息（导出用，不分页） */
    public List<Contact> getAllContactsForExport(String userId) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getAllContactsForExport: userId参数为空");
            return contactList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT ct_id, ct_name, ct_mf, ct_em, ct_yb, ct_wx, ct_qq, " +
                         "ct_ad, ct_birth, ct_phone, ct_favorite " +
                         "FROM contact_info " +
                         "WHERE user_id = ? AND ct_delete = 0 " +
                         "ORDER BY ct_favorite DESC, ct_id";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtYb(rs.getString("ct_yb"));
                contact.setCtWx(rs.getString("ct_wx"));
                contact.setCtQq(rs.getString("ct_qq"));
                contact.setCtAd(rs.getString("ct_ad"));
                contact.setCtBirth(rs.getString("ct_birth"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contactList.add(contact);
            }
        } catch (SQLException e) {
            LOGGER.error("getAllContactsForExport查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }

    // =============================================
    // 扩展：用户个性化设置存取
    // =============================================
    /**
     * 获取用户个性化设置 JSON
     * @param userId 用户ID
     * @return 设置 JSON 字符串，若不存在返回 null
     */
    public String getUserSettings(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getUserSettings: userId参数为空");
            return null;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT settings_json FROM user_settings WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("settings_json");
            }
        } catch (SQLException e) {
            LOGGER.error("getUserSettings查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    /**
     * 保存用户个性化设置 JSON（存在则更新，不存在则插入）
     * @param userId 用户ID
     * @param settingsJson 设置 JSON 字符串
     * @return 是否成功
     */
    public boolean saveUserSettings(String userId, String settingsJson) {
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("saveUserSettings: userId参数为空");
            return false;
        }
        if (settingsJson == null) {
            settingsJson = "{}";
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = dialect.buildUpsert("user_settings", "user_id", "?",
                    new String[]{"settings_json"}, new String[]{"?"});
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setString(2, settingsJson);
            ps.executeUpdate();
            LOGGER.info("saveUserSettings: userId={}, 保存成功", userId);
            return true;
        } catch (SQLException e) {
            LOGGER.error("saveUserSettings异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /** 修改用户密码（新密码使用 BCrypt 加密存储） */
    public boolean updatePassword(String userId, String newPassword) {
        if (userId == null || userId.trim().isEmpty() || newPassword == null) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE user_info SET user_password = ? WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            // 使用 BCrypt 对新密码进行加密
            ps.setString(1, passwordEncoder.encode(newPassword));
            ps.setString(2, userId.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.error("updatePassword异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    // =============================================
    // 安全增强：密码验证与用户存在性检查
    // =============================================

    /**
     * 验证用户密码（兼容 BCrypt 哈希与旧版明文）
     * 对于旧版明文密码，验证成功后自动升级为 BCrypt 哈希存储
     *
     * @param userId      用户ID
     * @param rawPassword 用户输入的明文密码
     * @return true 密码正确，false 密码错误
     */
    public boolean checkPassword(String userId, String rawPassword) {
        if (userId == null || userId.trim().isEmpty() || rawPassword == null) {
            return false;
        }
        String storedPassword = getUser(userId);
        if (storedPassword == null) {
            return false;
        }

        // 判断是否为 BCrypt 哈希（BCrypt 哈希以 $2a$、$2b$ 或 $2y$ 开头）
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            // BCrypt 哈希 — 使用匹配器验证
            boolean matched = passwordEncoder.matches(rawPassword, storedPassword);
            if (!matched) {
                LOGGER.warn("checkPassword: 密码验证失败（BCrypt）, userId: {}", userId);
            }
            return matched;
        } else {
            // 旧版明文密码 — 兼容处理
            boolean matched = storedPassword.equals(rawPassword);
            if (matched) {
                LOGGER.info("checkPassword: 检测到旧版明文密码，自动升级为 BCrypt 哈希, userId: {}", userId);
                // 自动升级为 BCrypt 哈希
                updatePassword(userId, rawPassword);
            } else {
                LOGGER.warn("checkPassword: 密码验证失败（明文）, userId: {}", userId);
            }
            return matched;
        }
    }

    /**
     * 检查用户是否存在
     * 仅检查用户记录是否存在（不返回密码），用于替代 getUser() 仅做存在性判断的场景
     *
     * @param userId 用户ID
     * @return true 用户存在，false 不存在
     */
    public boolean userExists(String userId) {
        if (userId == null || userId.trim().isEmpty()) return false;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT 1 FROM user_info WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            LOGGER.error("userExists查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return false;
    }

    // =============================================
    // 扩展方法：获取近期生日的联系人
    // =============================================
    /**
     * 获取未来N天内过生日的联系人（不含黑名单）
     * @param userId 用户ID
     * @param days 未来天数（含今天）
     * @return 即将过生日的联系人列表
     */
    public List<Contact> getUpcomingBirthdays(String userId, int days) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return contactList;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            // 获取所有有生日的正常联系人
            String sql = "SELECT ct_id, ct_name, ct_birth, ct_phone, ct_mf, ct_favorite " +
                         "FROM contact_info " +
                         "WHERE user_id = ? AND ct_delete = 0 " +
                         "AND ct_birth IS NOT NULL AND ct_birth <> '' " +
                         "ORDER BY ct_name";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();

            java.time.LocalDate today = java.time.LocalDate.now();
            while (rs.next()) {
                String birthStr = rs.getString("ct_birth");
                if (birthStr == null || birthStr.trim().isEmpty()) continue;
                try {
                    java.time.LocalDate birth = java.time.LocalDate.parse(birthStr.trim());
                    // 计算今年生日
                    java.time.LocalDate thisYearBirth = java.time.LocalDate.of(
                        today.getYear(), birth.getMonth(), birth.getDayOfMonth());
                    // 如果今年生日已过，取明年
                    if (thisYearBirth.isBefore(today)) {
                        thisYearBirth = thisYearBirth.plusYears(1);
                    }
                    long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(today, thisYearBirth);
                    if (daysUntil >= 0 && daysUntil <= days) {
                        Contact contact = new Contact();
                        contact.setCtId(rs.getString("ct_id"));
                        contact.setCtName(rs.getString("ct_name"));
                        contact.setCtBirth(birthStr.trim());
                        contact.setCtPhone(rs.getString("ct_phone"));
                        contact.setCtMf(rs.getString("ct_mf"));
                        contact.setCtFavorite(rs.getInt("ct_favorite"));
                        // 用临时字段传递剩余天数（借ctAd字段传递）
                        contact.setCtAd(String.valueOf(daysUntil));
                        contactList.add(contact);
                    }
                } catch (Exception e) {
                    // 日期解析失败，跳过
                }
            }
            // 按距离生日天数排序
            contactList.sort((a, b) -> {
                try {
                    return Integer.compare(
                        Integer.parseInt(a.getCtAd() == null ? "999" : a.getCtAd()),
                        Integer.parseInt(b.getCtAd() == null ? "999" : b.getCtAd()));
                } catch (Exception e) { return 0; }
            });
        } catch (SQLException e) {
            LOGGER.error("getUpcomingBirthdays查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }

    // =============================================
    // 扩展：备份还原相关方法
    // =============================================

    /**
     * 获取用户全部事项（导出用，含所有状态）
     */
    public List<Matter> getAllMattersForExport(String userId) {
        List<Matter> matterList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getAllMattersForExport: userId参数为空");
            return matterList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT m.matter_id, m.ct_id, m.matter_time, m.matter, m.matter_delete, m.repeat_type, m.repeat_end " +
                         "FROM matter_info m " +
                         "INNER JOIN contact_info c ON m.ct_id = c.ct_id " +
                         "WHERE c.user_id = ? " +
                         "ORDER BY m.matter_time";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Matter matter = new Matter();
                matter.setMatterId(rs.getString("matter_id"));
                matter.setCtId(rs.getString("ct_id"));
                matter.setMatterTime(rs.getString("matter_time"));
                matter.setMatter(rs.getString("matter"));
                matter.setMatterDelete(rs.getInt("matter_delete"));
                matter.setRepeatType(rs.getString("repeat_type"));
                matter.setRepeatEnd(rs.getString("repeat_end"));
                matterList.add(matter);
            }
        } catch (SQLException e) {
            LOGGER.error("getAllMattersForExport查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return matterList;
    }

    /**
     * 获取用户全部联系人（含黑名单）用于导出
     */
    public List<Contact> getAllContactsIncludingBlockedForExport(String userId) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getAllContactsIncludingBlockedForExport: userId参数为空");
            return contactList;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            // 增加 LEFT JOIN contact_pic_info 以获取联系人头像
            String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_em, c.ct_yb, c.ct_wx, c.ct_qq, " +
                         "c.ct_ad, c.ct_birth, c.ct_phone, c.ct_favorite, c.ct_delete, " +
                         "cp.pic_name " +
                         "FROM contact_info c " +
                         "LEFT JOIN contact_pic_info cp ON c.ct_id = cp.ct_id " +
                         "WHERE c.user_id = ? " +
                         "ORDER BY c.ct_favorite DESC, c.ct_id";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtEm(rs.getString("ct_em"));
                contact.setCtYb(rs.getString("ct_yb"));
                contact.setCtWx(rs.getString("ct_wx"));
                contact.setCtQq(rs.getString("ct_qq"));
                contact.setCtAd(rs.getString("ct_ad"));
                contact.setCtBirth(rs.getString("ct_birth"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contact.setCtDelete(rs.getInt("ct_delete"));
                contact.setPicName(rs.getString("pic_name"));
                contactList.add(contact);
            }
            // 批量加载所有联系人的分组信息
            if (!contactList.isEmpty()) {
                List<String> ctIds = new ArrayList<>();
                for (Contact c : contactList) ctIds.add(c.getCtId());
                Map<String, List<GroupInfo>> groupsMap = getContactGroupsBatch(ctIds);
                for (Contact c : contactList) {
                    c.setGroups(groupsMap.get(c.getCtId()));
                }
            }
        } catch (SQLException e) {
            LOGGER.error("getAllContactsIncludingBlockedForExport查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }

    /**
     * 带指定ID添加事项（用于备份还原）
     */
    public boolean addMatterWithId(String matterId, String matterTime, String matter,
                                   String ctId, int matterDelete, String repeatType, String repeatEnd) {
        if (matterId == null || matterId.trim().isEmpty() || ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("addMatterWithId: matterId或ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO matter_info (matter_id, ct_id, matter_time, matter, matter_delete, repeat_type, repeat_end) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, matterId.trim());
            ps.setString(2, ctId.trim());
            ps.setString(3, matterTime != null ? matterTime.trim() : "");
            ps.setString(4, matter != null ? matter.trim() : "");
            ps.setInt(5, matterDelete);
            ps.setString(6, (repeatType != null && !"null".equals(repeatType) && !"none".equals(repeatType)) ? repeatType.trim() : null);
            ps.setString(7, (repeatEnd != null && !repeatEnd.isEmpty() && !"null".equals(repeatEnd)) ? repeatEnd.trim() : null);
            int rows = ps.executeUpdate();
            LOGGER.info("addMatterWithId: matterId={}, ctId={}, 影响行数={}", matterId, ctId, rows);
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("addMatterWithId插入异常, matterId: {}", matterId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * 带指定ID添加联系人（用于备份还原）
     */
    public boolean addContactWithId(Contact contact) {
        if (contact.getCtId() == null || contact.getCtId().trim().isEmpty()) return false;
        if (contact.getUserId() == null || contact.getUserId().trim().isEmpty()) return false;
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            // 1. 插入联系人基本信息
            String sql = "INSERT INTO contact_info (ct_id, user_id, ct_name, ct_ad, ct_yb, ct_qq, ct_wx, " +
                         "ct_em, ct_mf, ct_birth, ct_phone, ct_delete, ct_favorite) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, contact.getCtId().trim());
            ps.setString(2, contact.getUserId().trim());
            ps.setString(3, contact.getCtName() != null ? contact.getCtName() : "");
            ps.setString(4, contact.getCtAd() != null ? contact.getCtAd() : "");
            ps.setString(5, contact.getCtYb() != null ? contact.getCtYb() : "");
            ps.setString(6, contact.getCtQq() != null ? contact.getCtQq() : "");
            ps.setString(7, contact.getCtWx() != null ? contact.getCtWx() : "");
            ps.setString(8, contact.getCtEm() != null ? contact.getCtEm() : "");
            ps.setString(9, contact.getCtMf() != null ? contact.getCtMf() : "");
            ps.setString(10, contact.getCtBirth() != null ? contact.getCtBirth() : "");
            ps.setString(11, contact.getCtPhone() != null ? contact.getCtPhone() : "");
            ps.setInt(12, contact.getCtDelete() != null ? contact.getCtDelete() : 0);
            ps.setInt(13, contact.getCtFavorite() != null ? contact.getCtFavorite() : 0);
            int rows = ps.executeUpdate();
            if (rows <= 0) { conn.rollback(); return false; }
            ps.close();

            // 2. 还原联系人头像（如果有 picName）
            if (contact.getPicName() != null && !contact.getPicName().isEmpty()) {
                String picId = "PIC" + contact.getCtId().substring(2);
                ps = conn.prepareStatement(
                    "INSERT INTO contact_pic_info (pic_id, ct_id, pic_name) VALUES (?, ?, ?)");
                ps.setString(1, picId);
                ps.setString(2, contact.getCtId().trim());
                ps.setString(3, contact.getPicName());
                ps.executeUpdate();
                ps.close();
            }

            // 3. 还原联系人分组（如果有 groups）
            if (contact.getGroups() != null && !contact.getGroups().isEmpty()) {
                ps = conn.prepareStatement(
                    "INSERT INTO contact_group (ct_id, group_id) VALUES (?, ?)");
                for (GroupInfo g : contact.getGroups()) {
                    if (g.getGroupId() != null && !g.getGroupId().trim().isEmpty()) {
                        ps.setString(1, contact.getCtId().trim());
                        ps.setString(2, g.getGroupId().trim());
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
                ps.close();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            LOGGER.error("addContactWithId插入异常, ctId: {}", contact.getCtId(), e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * 删除用户的所有联系人图片记录（用于还原前清空）
     */
    public int deleteAllContactPicsByUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return 0;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(
                "DELETE FROM contact_pic_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            return ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("deleteAllContactPicsByUser异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return 0;
    }

    /**
     * 删除用户的所有联系人（用于还原前清空）
     */
    public int deleteAllContactsByUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return 0;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            // 先删子表（matter_info → contact_pic_info → contact_group → contact_info）
            ps = conn.prepareStatement(
                "DELETE FROM matter_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            ps.executeUpdate();
            ps.close();

            ps = conn.prepareStatement(
                "DELETE FROM contact_pic_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            ps.executeUpdate();
            ps.close();

            ps = conn.prepareStatement(
                "DELETE FROM contact_group WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            ps.executeUpdate();
            ps.close();

            ps = conn.prepareStatement("DELETE FROM contact_info WHERE user_id = ?");
            ps.setString(1, userId.trim());
            return ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("deleteAllContactsByUser异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return 0;
    }

    /**
     * 删除用户的所有事项（用于还原前清空）
     */
    public int deleteAllMattersByUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return 0;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(
                "DELETE FROM matter_info WHERE ct_id IN (SELECT ct_id FROM contact_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            return ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("deleteAllMattersByUser异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return 0;
    }

    /**
     * 删除用户的所有分组（同时清理contact_group关联，用于备份还原前清空）
     */
    public int deleteAllGroupsByUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return 0;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            // 先删除分组关联（contact_group），再删除分组定义（group_info）
            ps = conn.prepareStatement(
                "DELETE FROM contact_group WHERE group_id IN (SELECT group_id FROM group_info WHERE user_id = ?)");
            ps.setString(1, userId.trim());
            ps.executeUpdate();
            ps.close();

            ps = conn.prepareStatement("DELETE FROM group_info WHERE user_id = ?");
            ps.setString(1, userId.trim());
            return ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("deleteAllGroupsByUser异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, null); }
        return 0;
    }

    // =============================================
    // 分组管理方法
    // =============================================

    /**
     * 获取当前用户的所有分组（含各分组下的联系人数量）
     * @param userId 用户ID
     * @return 分组列表
     */
    public List<GroupInfo> getUserGroups(String userId) {
        List<GroupInfo> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return list;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT g.group_id, g.user_id, g.group_name, g.group_color, " +
                         "(SELECT COUNT(*) FROM contact_group cg WHERE cg.group_id = g.group_id) AS contact_count " +
                         "FROM group_info g WHERE g.user_id = ? ORDER BY g.group_id";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                GroupInfo g = new GroupInfo();
                g.setGroupId(rs.getString("group_id"));
                g.setUserId(rs.getString("user_id"));
                g.setGroupName(rs.getString("group_name"));
                g.setGroupColor(rs.getString("group_color"));
                g.setContactCount(rs.getInt("contact_count"));
                list.add(g);
            }
        } catch (SQLException e) {
            LOGGER.error("getUserGroups查询异常, userId: {}", userId, e);
        } finally { closeResources(conn, ps, rs); }
        return list;
    }

    /**
     * 获取当前联系人所属的所有分组
     * @param ctId 联系人ID
     * @return 分组列表
     */
    public List<GroupInfo> getContactGroups(String ctId) {
        List<GroupInfo> list = new ArrayList<>();
        if (ctId == null || ctId.trim().isEmpty()) return list;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT g.group_id, g.user_id, g.group_name, g.group_color " +
                         "FROM group_info g INNER JOIN contact_group cg ON g.group_id = cg.group_id " +
                         "WHERE cg.ct_id = ? ORDER BY g.group_id";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                GroupInfo g = new GroupInfo();
                g.setGroupId(rs.getString("group_id"));
                g.setUserId(rs.getString("user_id"));
                g.setGroupName(rs.getString("group_name"));
                g.setGroupColor(rs.getString("group_color"));
                list.add(g);
            }
        } catch (SQLException e) {
            LOGGER.error("getContactGroups查询异常, ctId: {}", ctId, e);
        } finally { closeResources(conn, ps, rs); }
        return list;
    }

    /**
     * 批量获取多个联系人的分组信息（避免 N+1 查询）
     * @param ctIds 联系人ID列表
     * @return ctId -> 分组列表 的映射
     */
    public Map<String, List<GroupInfo>> getContactGroupsBatch(List<String> ctIds) {
        Map<String, List<GroupInfo>> result = new HashMap<>();
        if (ctIds == null || ctIds.isEmpty()) return result;
        // 初始化空列表
        for (String ctId : ctIds) {
            if (ctId != null && !ctId.trim().isEmpty()) {
                result.put(ctId.trim(), new ArrayList<>());
            }
        }
        if (result.isEmpty()) return result;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT cg.ct_id, g.group_id, g.user_id, g.group_name, g.group_color " +
                "FROM group_info g INNER JOIN contact_group cg ON g.group_id = cg.group_id " +
                "WHERE cg.ct_id IN (");
            for (int i = 0; i < result.size(); i++) {
                sql.append(i > 0 ? ",?" : "?");
            }
            sql.append(") ORDER BY cg.ct_id, g.group_id");
            ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            for (String ctId : result.keySet()) {
                ps.setString(idx++, ctId);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                String ctId = rs.getString("ct_id");
                GroupInfo g = new GroupInfo();
                g.setGroupId(rs.getString("group_id"));
                g.setUserId(rs.getString("user_id"));
                g.setGroupName(rs.getString("group_name"));
                g.setGroupColor(rs.getString("group_color"));
                List<GroupInfo> groups = result.get(ctId);
                if (groups != null) {
                    groups.add(g);
                }
            }
        } catch (SQLException e) {
            LOGGER.error("getContactGroupsBatch查询异常", e);
        } finally { closeResources(conn, ps, rs); }
        return result;
    }

    /**
     * 获取最大分组ID的数字部分
     */
    public int getMaxGroupId() {
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = dialect.buildMaxIdQuery("group_info", "group_id", 1);
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("max_id");
        } catch (SQLException e) {
            LOGGER.error("getMaxGroupId查询异常", e);
        } finally { closeResources(conn, ps, rs); }
        return 0;
    }

    /**
     * 新增分组
     */
    public boolean addGroup(String userId, String groupId, String groupName, String groupColor) {
        if (userId == null || userId.trim().isEmpty() || groupId == null || groupId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO group_info (group_id, user_id, group_name, group_color) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, groupId.trim());
            ps.setString(2, userId.trim());
            ps.setString(3, groupName != null ? groupName.trim() : "");
            ps.setString(4, groupColor != null ? groupColor.trim() : "#0078D4");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.error("addGroup插入异常, groupId: {}", groupId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /**
     * 更新分组名称和颜色
     */
    public boolean updateGroup(String groupId, String groupName, String groupColor) {
        if (groupId == null || groupId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE group_info SET group_name = ?, group_color = ? WHERE group_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, groupName != null ? groupName.trim() : "");
            ps.setString(2, groupColor != null ? groupColor.trim() : "#0078D4");
            ps.setString(3, groupId.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.error("updateGroup更新异常, groupId: {}", groupId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /**
     * 删除分组（同时删除关联表中的记录）
     */
    public boolean deleteGroup(String groupId) {
        if (groupId == null || groupId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            ps = conn.prepareStatement("DELETE FROM contact_group WHERE group_id = ?");
            ps.setString(1, groupId.trim()); ps.executeUpdate(); ps.close();
            ps = conn.prepareStatement("DELETE FROM group_info WHERE group_id = ?");
            ps.setString(1, groupId.trim());
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            LOGGER.error("deleteGroup异常, groupId: {}", groupId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /**
     * 设置联系人的分组（先删后插）
     * @param ctId 联系人ID
     * @param groupIds 分组ID列表
     */
    public boolean setContactGroups(String ctId, List<String> groupIds) {
        if (ctId == null || ctId.trim().isEmpty()) return false;
        Connection conn = null; PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            // 删除旧关联
            ps = conn.prepareStatement("DELETE FROM contact_group WHERE ct_id = ?");
            ps.setString(1, ctId.trim()); ps.executeUpdate(); ps.close();
            // 插入新关联
            if (groupIds != null && !groupIds.isEmpty()) {
                ps = conn.prepareStatement("INSERT INTO contact_group (ct_id, group_id) VALUES (?, ?)");
                for (String gid : groupIds) {
                    if (gid != null && !gid.trim().isEmpty()) {
                        ps.setString(1, ctId.trim());
                        ps.setString(2, gid.trim());
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            LOGGER.error("setContactGroups异常, ctId: {}", ctId, e);
        } finally { closeResources(conn, ps, null); }
        return false;
    }

    /**
     * 按分组筛选联系人（支持分页和排序）
     */
    public List<Contact> getContactsByGroup(String userId, String groupId, int page, int pageSize, int ctDelete, String sortField, String sortAsc) {
        List<Contact> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty() || groupId == null || groupId.trim().isEmpty()) return list;
        // 排序白名单
        final Set<String> ALLOWED_SORT = new HashSet<>(
            Arrays.asList("ctName", "ctMf", "ctPhone", "ctEm", "ctId", "ctFavorite"));
        if (sortField == null || !ALLOWED_SORT.contains(sortField)) sortField = "ctName";
        if (sortAsc == null || (!"ASC".equalsIgnoreCase(sortAsc) && !"DESC".equalsIgnoreCase(sortAsc))) sortAsc = "ASC";
        // Java字段名 → 数据库列名映射（姓名用GBK拼音排序）
        String
 dbColumn;
        switch (sortField) {
            case "ctName":     dbColumn = dialect.nameOrderExpr("c"); break;
            case "ctMf":       dbColumn = "c.ct_mf"; break;
            case "ctPhone":    dbColumn = "c.ct_phone"; break;
            case "ctEm":       dbColumn = "c.ct_em"; break;
            case "ctId":       dbColumn = "c.ct_id"; break;
            case "ctFavorite": dbColumn = "c.ct_favorite"; break;
            default:           dbColumn = dialect.nameOrderExpr("c");
        }
        String orderClause = "ORDER BY c.ct_favorite DESC, " + dbColumn + " " + sortAsc;
        if (page < 1) page = 1;
        if (pageSize <= 0) pageSize = 6;
        if (pageSize == -1) {
            Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
            try {
                conn = getConnection();
                String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_favorite, p.pic_name " +
                             "FROM contact_info c " +
                             "INNER JOIN contact_group cg ON c.ct_id = cg.ct_id " +
                             "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                             "WHERE c.user_id = ? AND c.ct_delete = ? AND cg.group_id = ? " +
                             orderClause;
                ps = conn.prepareStatement(sql);
                ps.setString(1, userId.trim());
                ps.setInt(2, ctDelete);
                ps.setString(3, groupId.trim());
                rs = ps.executeQuery();
                while (rs.next()) {
                    Contact ct = new Contact();
                    ct.setCtId(rs.getString("ct_id"));
                    ct.setCtName(rs.getString("ct_name"));
                    ct.setCtMf(rs.getString("ct_mf"));
                    ct.setCtPhone(rs.getString("ct_phone"));
                    ct.setCtEm(rs.getString("ct_em"));
                    ct.setCtFavorite(rs.getInt("ct_favorite"));
                    ct.setPicName(rs.getString("pic_name"));
                    list.add(ct);
                }
            } catch (SQLException e) {
                LOGGER.error("getContactsByGroup查询异常", e);
            } finally { closeResources(conn, ps, rs); }
            return list;
        }
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            int offset = (page - 1) * pageSize;
            String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_em, c.ct_favorite, p.pic_name " +
                         "FROM contact_info c " +
                         "INNER JOIN contact_group cg ON c.ct_id = cg.ct_id " +
                         "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                         "WHERE c.user_id = ? AND c.ct_delete = ? AND cg.group_id = ? " +
                         orderClause + " " +
                         dialect.paginate(offset, pageSize);
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, ctDelete);
            ps.setString(3, groupId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact ct = new Contact();
                ct.setCtId(rs.getString("ct_id"));
                ct.setCtName(rs.getString("ct_name"));
                ct.setCtMf(rs.getString("ct_mf"));
                ct.setCtPhone(rs.getString("ct_phone"));
                ct.setCtEm(rs.getString("ct_em"));
                ct.setCtFavorite(rs.getInt("ct_favorite"));
                ct.setPicName(rs.getString("pic_name"));
                list.add(ct);
            }
        } catch (SQLException e) {
            LOGGER.error("getContactsByGroup查询异常", e);
        } finally { closeResources(conn, ps, rs); }
        return list;
    }

    /**
     * 获取某分组下的联系人总数
     */
    public int getContactCountByGroup(String userId, String groupId, int ctDelete) {
        if (userId == null || userId.trim().isEmpty() || groupId == null || groupId.trim().isEmpty()) return 0;
        Connection conn = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT COUNT(*) AS total FROM contact_info c " +
                         "INNER JOIN contact_group cg ON c.ct_id = cg.ct_id " +
                         "WHERE c.user_id = ? AND c.ct_delete = ? AND cg.group_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            ps.setInt(2, ctDelete);
            ps.setString(3, groupId.trim());
            rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            LOGGER.error("getContactCountByGroup查询异常", e);
        } finally { closeResources(conn, ps, rs); }
        return 0;
    }

    // =============================================
    // 21. updateContactAccessTime - 记录联系人访问时间
    // =============================================
    /**
     * 更新联系人的最近访问时间为当前时间
     * 用于首页「最近联系人」功能
     * @param ctId 联系人ID
     * @return 更新是否成功
     */
    public boolean updateContactAccessTime(String ctId) {
        if (ctId == null || ctId.trim().isEmpty()) {
            LOGGER.warn("updateContactAccessTime: ctId参数为空");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            String sql = "UPDATE contact_info SET ct_access_time = " + dialect.currentTimestamp() +
                         " WHERE ct_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, ctId.trim());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            LOGGER.error("updateContactAccessTime更新异常, ctId: {}", ctId, e);
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    // =============================================
    // 22. getRecentContacts - 获取最近访问的联系人
    // =============================================
    /**
     * 获取当前用户最近访问过的联系人列表（按访问时间降序）
     * 用于首页「最近联系人」Widget
     * @param userId 用户ID
     * @param limit  返回的最大条数
     * @return 最近访问的联系人列表
     */
    public List<Contact> getRecentContacts(String userId, int limit) {
        List<Contact> contactList = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            LOGGER.warn("getRecentContacts: userId参数为空");
            return contactList;
        }
        if (limit <= 0) limit = 10;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT c.ct_id, c.ct_name, c.ct_mf, c.ct_phone, c.ct_favorite, c.ct_access_time, p.pic_name " +
                         "FROM contact_info c " +
                         "LEFT JOIN contact_pic_info p ON c.ct_id = p.ct_id " +
                         "WHERE c.user_id = ? AND c.ct_delete = 0 AND c.ct_access_time IS NOT NULL " +
                         "ORDER BY c.ct_access_time DESC " +
                         dialect.paginate(0, limit);
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                Contact contact = new Contact();
                contact.setCtId(rs.getString("ct_id"));
                contact.setCtName(rs.getString("ct_name"));
                contact.setCtMf(rs.getString("ct_mf"));
                contact.setCtPhone(rs.getString("ct_phone"));
                contact.setCtFavorite(rs.getInt("ct_favorite"));
                contact.setPicName(rs.getString("pic_name"));
                contactList.add(contact);
            }
        } catch (SQLException e) {
            LOGGER.error("getRecentContacts查询异常, userId: {}", userId, e);
        } finally {
            closeResources(conn, ps, rs);
        }
        return contactList;
    }
}
