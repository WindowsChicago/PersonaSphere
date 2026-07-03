package com.contacts.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 安全配置
 *
 * 1. 关闭 CSRF（无状态 API 不需要）
 * 2. 设置无状态会话（STATELESS）
 * 3. 配置公开路径（登录/注册）与受保护路径
 * 4. 注册 JWT 过滤器
 * 5. 提供 BCrypt 密码编码器 Bean
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 关闭 CSRF（API 服务不需要）
            .csrf(csrf -> csrf.disable())
            // 启用 CORS（复用 WebConfig 中的配置）
            .cors(cors -> {})
            // 无状态会话 — 每次请求独立鉴权
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置路径权限
            .authorizeRequests(auth -> auth
                // 登录 & 注册 & 用户检查 -> 公开
                .antMatchers("/api/user/login", "/api/user/register", "/api/user/check").permitAll()
                // 其他所有 /api/** 请求需要认证
                .antMatchers("/api/**").authenticated()
                // 非 API 路径放行（静态资源等）
                .anyRequest().permitAll()
            )
            // 注册 JWT 过滤器（在 UsernamePasswordAuthenticationFilter 之前执行）
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt 密码编码器
     * 对用户密码进行哈希处理，确保密码不以明文存储
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
