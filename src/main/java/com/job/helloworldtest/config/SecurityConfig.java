package com.job.helloworldtest.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.HashMap;
import java.util.Map;


/**
 * Spring Security安全配置类
 * 用于配置系统的安全策略，包括认证、授权、登录处理等
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置安全过滤器链
     * 定义HTTP请求的安全策略，包括CSRF保护、URL权限控制、登录配置等
     *
     * @param http HttpSecurity对象，用于构建安全配置
     * @return SecurityFilterChain 安全过滤器链
     * @throws Exception 配置过程中可能出现的异常
     */
    @Bean
    // @Order(1)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF保护
                .csrf(AbstractHttpConfigurer::disable)
                // 配置URL访问权限
                .authorizeHttpRequests(auth -> auth
                        // 允许所有人访问登录接口
                        .requestMatchers("/api/login").permitAll()
                        // HelloWorld接口需要认证
                        .requestMatchers("/api/hello").authenticated()
                        // 其他所有请求都需要身份验证
                        .anyRequest().authenticated()
                )
                // 配置表单登录
                .formLogin(form -> form
                        // 设置登录处理URL
                        .loginProcessingUrl("/api/login")
                        // 登录成功处理器
                        .successHandler((request, response, authentication) -> {
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            Map<String, Object> result = new HashMap<>();
                            result.put("success", true);
                            result.put("message", "登录成功");
                            result.put("user", authentication.getName());
                            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                        })
                        // 登录失败处理器
                        .failureHandler((request, response, exception) -> {
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            Map<String, Object> result = new HashMap<>();
                            result.put("success", false);
                            result.put("message", "登录失败");
                            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                        })
                        // 允许所有用户访问登录页面
                        .permitAll()
                )
                // 配置会话管理策略
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        return http.build();
    }

    /**
     * 配置用户详情服务
     * 提供用户认证所需的信息，此处使用内存存储用户信息
     *
     * @return UserDetailsService 用户详情服务实例
     */
    @Bean
    // @Primary
    public UserDetailsService userDetailsService() {
        // 创建测试用户，实际开发过程信息从数据库中获取。
        UserDetails user = User.builder()
                .username("test")
                .password(passwordEncoder().encode("123456"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(user);
    }

    /**
     * 配置密码编码器
     * 用于加密和验证用户密码，使用BCrypt算法
     *
     * @return PasswordEncoder 密码编码器实例
     */
    @Bean
    // @ConditionalOnMissingBean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}