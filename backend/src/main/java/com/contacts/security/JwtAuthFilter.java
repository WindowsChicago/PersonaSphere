package com.contacts.security;

import com.contacts.util.DBUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 * 从请求头中提取 Token，验证后将用户信息注入 Spring Security 上下文
 *
 * 安全校验：
 * 1. 验证 Token 的签名和有效期
 * 2. 检查用户是否仍存在于数据库（防止已注销账户的 Token 被滥用）
 * 3. 校验请求中的 userId 参数与 Token 中的 userId 一致（防止越权访问他人数据）
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    @Lazy
    private DBUtil dbUtil;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** 白名单路径 — 不需 Token 认证 */
    private static final String[] WHITE_LIST = {
        "/api/user/login",
        "/api/user/register",
        "/api/user/check"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // CORS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 白名单路径直接放行
        for (String whitePath : WHITE_LIST) {
            if (path.equals(whitePath)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        // 非 API 路径（静态资源如 /uploads/**）不需 Token 认证
        if (!path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 从请求头获取 Token
        String token = extractToken(request);

        if (token == null) {
            LOGGER.warn("JWT Token 缺失, path: {}", path);
            sendUnauthorized(response, "未提供认证令牌");
            return;
        }

        String tokenUserId = jwtUtil.getUserIdFromToken(token);
        if (tokenUserId == null) {
            LOGGER.warn("JWT Token 无效或已过期, path: {}", path);
            sendUnauthorized(response, "认证令牌无效或已过期");
            return;
        }

        // ========== 安全校验 1：检查用户是否存在（防止已注销账户的 Token 被滥用） ==========
        if (!dbUtil.userExists(tokenUserId)) {
            LOGGER.warn("Token 中的用户已不存在, userId: {}, path: {}", tokenUserId, path);
            sendUnauthorized(response, "用户不存在或已注销");
            return;
        }

        // ========== 安全校验 2：校验请求中的 userId 参数与 Token 一致 ==========
        // 对于 GET/DELETE：从 query parameter 读取 userId
        // 对于 POST/PUT：从请求体 JSON 中读取 userId
        String paramUserId = null;

        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)) {
            // 检查是否为 multipart 文件上传请求
            // 若是则不能包装请求体（CachedBodyRequestWrapper 会消耗 InputStream），
            // 否则 Spring MultipartResolver 无法解析文件部分
            String contentType = request.getContentType();
            boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");

            if (isMultipart) {
                // multipart 请求：userId 作为 form 参数传递，通过 getParameter 读取
                paramUserId = request.getParameter("userId");
            } else {
                // 非 multipart 请求：包装请求以缓存请求体，然后解析 JSON 中的 userId
                CachedBodyRequestWrapper cachedRequest = new CachedBodyRequestWrapper(request);
                request = cachedRequest;
                try {
                    String body = cachedRequest.getBodyAsString();
                    if (StringUtils.hasText(body)) {
                        JsonNode jsonNode = OBJECT_MAPPER.readTree(body);
                        if (jsonNode.has("userId")) {
                            paramUserId = jsonNode.get("userId").asText();
                        }
                        // 也检查 data 嵌套对象中的 userId（部分 API 使用此结构）
                        if (paramUserId == null && jsonNode.has("data") && jsonNode.get("data").has("userId")) {
                            paramUserId = jsonNode.get("data").get("userId").asText();
                        }
                    }
                } catch (Exception e) {
                    LOGGER.warn("无法解析 POST/PUT 请求体中的 userId, path: {}", path);
                }
            }
        } else {
            // GET/DELETE：从 query parameter 读取
            paramUserId = request.getParameter("userId");
        }

        if (paramUserId != null && !paramUserId.trim().isEmpty() && !paramUserId.trim().equals(tokenUserId)) {
            LOGGER.warn("userId 参数与 Token 不匹配, paramUserId: {}, tokenUserId: {}, path: {}",
                    paramUserId, tokenUserId, path);
            sendForbidden(response, "无权访问其他用户的数据");
            return;
        }

        // 将 userId 注入 SecurityContext
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(tokenUserId, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 将 userId 放入 request attribute
        request.setAttribute("userId", tokenUserId);

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 Bearer Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 返回 401 未授权响应
     */
    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\",\"data\":null}");
    }

    /**
     * 返回 403 禁止访问响应
     */
    private void sendForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"" + message + "\",\"data\":null}");
    }
}
