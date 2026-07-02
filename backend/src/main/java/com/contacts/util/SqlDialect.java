package com.contacts.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * SQL 方言适配器
 * 根据当前激活的 Spring Profile 自动识别数据库类型
 * Profile = sqlserver → SQL Server 语法
 * Profile = mysql     → MySQL 语法
 *
 * <p>切换数据库只需修改 application.yml 中的 spring.profiles.active 即可。
 */
@Component
public class SqlDialect {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqlDialect.class);

    private final String dbType;

    public SqlDialect(Environment environment) {
        String[] activeProfiles = environment.getActiveProfiles();
        String detected = "sqlserver"; // 默认
        if (activeProfiles.length > 0) {
            String profile = activeProfiles[0];
            if ("mysql".equalsIgnoreCase(profile)) {
                detected = "mysql";
            }
        }
        this.dbType = detected;
    }

    @PostConstruct
    public void init() {
        LOGGER.info("当前数据库方言: {} (由 spring.profiles.active 自动检测)", dbType);
    }

    public boolean isSqlServer() {
        return "sqlserver".equalsIgnoreCase(dbType);
    }

    public boolean isMySql() {
        return "mysql".equalsIgnoreCase(dbType);
    }

    // =============================================
    // 分页查询
    // =============================================

    /**
     * 获取分页 SQL 后缀
     * @param offset 偏移量
     * @param limit  每页条数
     * @return 分页子句
     */
    public String paginate(int offset, int limit) {
        if (isMySql()) {
            return "LIMIT " + limit + " OFFSET " + offset;
        }
        // SQL Server
        return "OFFSET " + offset + " ROWS FETCH NEXT " + limit + " ROWS ONLY";
    }

    // =============================================
    // 中文拼音排序表达式
    // =============================================

    /**
     * 返回按姓名拼音排序的 SQL 表达式（含表别名前缀）
     * MySQL: CONVERT(c.ct_name USING gbk)
     * SQL Server: c.ct_name COLLATE Chinese_PRC_CI_AS
     */
    public String nameOrderExpr(String alias) {
        if (isMySql()) {
            return "CONVERT(" + alias + ".ct_name USING gbk)";
        }
        // SQL Server: Chinese_PRC_CI_AS 按拼音排序
        return alias + ".ct_name COLLATE Chinese_PRC_CI_AS";
    }

    // =============================================
    // 获取最大 ID（ID 格式: 前缀 + 数字，如 CT001）
    // =============================================

    /**
     * 获取某表的最大 ID 数字部分
     * @param table      表名
     * @param idColumn   ID 列名
     * @param prefixLen  前缀长度（例如 "CT" 长度为 2）
     * @return 最大 ID 的 SQL 查询
     */
    public String buildMaxIdQuery(String table, String idColumn, int prefixLen) {
        if (isMySql()) {
            return "SELECT IFNULL(MAX(CAST(SUBSTRING(" + idColumn + ", " + (prefixLen + 1)
                    + ", LENGTH(" + idColumn + ") - " + prefixLen + ") AS SIGNED)), 0) AS max_id FROM " + table;
        }
        // SQL Server
        return "SELECT ISNULL(MAX(CAST(SUBSTRING(" + idColumn + ", " + (prefixLen + 1)
                + ", LEN(" + idColumn + ") - " + prefixLen + ") AS INT)), 0) AS max_id FROM " + table;
    }

    // =============================================
    // 日期时间函数
    // =============================================

    /**
     * 获取当前时间戳的 SQL 函数表达式
     */
    public String currentTimestamp() {
        return isMySql() ? "NOW()" : "GETDATE()";
    }

    /**
     * 获取日期加法 SQL 表达式
     * @param dateExpr 日期列或表达式
     * @param days     要加的天数
     */
    public String dateAddDays(String dateExpr, int days) {
        if (isMySql()) {
            return "DATE_ADD(" + dateExpr + ", INTERVAL " + days + " DAY)";
        }
        return "DATEADD(DAY, " + days + ", " + dateExpr + ")";
    }

    // =============================================
    // 空值处理
    // =============================================

    /**
     * 获取 ISNULL/IFNULL 表达式
     * @param expr       表达式
     * @param defaultVal 默认值
     */
    public String ifNull(String expr, String defaultVal) {
        if (isMySql()) {
            return "IFNULL(" + expr + ", " + defaultVal + ")";
        }
        return "ISNULL(" + expr + ", " + defaultVal + ")";
    }

    // =============================================
    // 字符串函数
    // =============================================

    /**
     * 获取字符串长度函数
     * @param col 列名或表达式
     */
    public String strLength(String col) {
        if (isMySql()) {
            return "LENGTH(" + col + ")";
        }
        return "LEN(" + col + ")";
    }

    // =============================================
    // UPSERT (INSERT 或 UPDATE)
    // =============================================

    /**
     * 构建 UPSERT 语句（参数数量与普通 INSERT 一致）
     * @param table     表名
     * @param keyColumn 主键列名
     * @param keyParam  主键参数占位符（如 ?）
     * @param columns   要插入/更新的列名数组
     * @param params    参数占位符数组（与 columns 对应）
     * @return UPSERT SQL 语句
     */
    public String buildUpsert(String table, String keyColumn, String keyParam,
                              String[] columns, String[] params) {
        if (isMySql()) {
            // MySQL: REPLACE INTO（参数数量与普通 INSERT 完全一致）
            StringBuilder sql = new StringBuilder();
            sql.append("REPLACE INTO ").append(table).append(" (");
            sql.append(keyColumn);
            for (String col : columns) {
                sql.append(", ").append(col);
            }
            sql.append(") VALUES (").append(keyParam);
            for (String param : params) {
                sql.append(", ").append(param);
            }
            sql.append(")");
            return sql.toString();
        }

        // SQL Server: MERGE
        StringBuilder sql = new StringBuilder();
        sql.append("MERGE ").append(table).append(" AS target ");
        sql.append("USING (SELECT ").append(keyParam).append(" AS ").append(keyColumn);
        for (int i = 0; i < columns.length; i++) {
            sql.append(", ").append(params[i]).append(" AS ").append(columns[i]);
        }
        sql.append(") AS source ON target.").append(keyColumn).append(" = source.").append(keyColumn);
        sql.append(" WHEN MATCHED THEN UPDATE SET ");
        for (int i = 0; i < columns.length; i++) {
            if (i > 0) sql.append(", ");
            sql.append(columns[i]).append(" = source.").append(columns[i]);
        }
        sql.append(" WHEN NOT MATCHED THEN INSERT (").append(keyColumn);
        for (String col : columns) {
            sql.append(", ").append(col);
        }
        sql.append(") VALUES (source.").append(keyColumn);
        for (String col : columns) {
            sql.append(", source.").append(col);
        }
        sql.append(");");
        return sql.toString();
    }
}
