package com.pet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域资源共享（CORS）配置类
 *
 * <p>在前后端分离的开发模式下，前端和后端通常部署在不同的端口或域名上，
 * 浏览器的同源策略会阻止跨域请求。该配置类通过注册 CORS 过滤器，
 * 允许前端应用跨域访问后端接口。</p>
 *
 * <p>注意：当前配置允许所有来源访问，仅适用于开发环境。
 * 生产环境应根据实际需求限制允许的来源地址。</p>
 *
 * @author pet
 */
@Configuration
public class CorsConfig {

    /**
     * 注册 CORS 过滤器 Bean
     *
     * <p>配置说明：</p>
     * <ul>
     *   <li>允许所有来源（Origin）的请求</li>
     *   <li>允许所有 HTTP 方法（GET、POST、PUT、DELETE 等）</li>
     *   <li>允许所有请求头</li>
     *   <li>允许携带凭证信息（如 Cookie）</li>
     *   <li>预检请求缓存时间为 3600 秒（1小时）</li>
     * </ul>
     *
     * @return CorsFilter 跨域过滤器实例
     */
    @Bean
    public CorsFilter corsFilter() {
        // 创建 CORS 配置对象
        CorsConfiguration config = new CorsConfiguration();

        // 允许所有来源访问（开发环境使用通配符模式）
        config.addAllowedOriginPattern("*");

        // 允许携带凭证信息（Cookie、Authorization 头等）
        config.setAllowCredentials(true);

        // 允许所有 HTTP 请求方法
        config.addAllowedMethod("*");

        // 允许所有请求头
        config.addAllowedHeader("*");

        // 允许所有响应头暴露给前端
        config.addExposedHeader("*");

        // 预检请求（OPTIONS）的缓存时间，单位秒
        config.setMaxAge(3600L);

        // 创建基于 URL 的 CORS 配置源，对所有路径生效
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
