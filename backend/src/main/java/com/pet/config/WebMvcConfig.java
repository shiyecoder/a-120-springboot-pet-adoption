package com.pet.config;

import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import com.alibaba.fastjson2.support.spring.http.converter.FastJsonHttpMessageConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Spring MVC 配置类
 *
 * <p>该配置类实现 {@link WebMvcConfigurer} 接口，用于自定义 Spring MVC 的行为，包括：</p>
 * <ul>
 *   <li>静态资源映射：将上传文件的访问路径映射到本地磁盘目录</li>
 *   <li>消息转换器：配置 Fastjson2 作为 JSON 序列化/反序列化工具，处理日期格式化等</li>
 * </ul>
 *
 * @author pet
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源映射
     *
     * <p>将 URL 路径 "/uploads/**" 映射到本地磁盘目录，
     * 使得上传的文件可以通过 HTTP 直接访问。</p>
     *
     * <p>例如：访问 http://localhost:8083/uploads/xxx.jpg
     * 将会读取 D:/基于springboot的宠物领养管理系统/uploads/xxx.jpg 文件</p>
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 /uploads/** 的请求映射到本地文件目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }

    /**
     * 配置 HTTP 消息转换器
     *
     * <p>使用 Fastjson2 替代默认的 Jackson 作为 JSON 消息转换器，
     * 主要用于统一日期格式化输出（yyyy-MM-dd HH:mm:ss），
     * 以及其他 JSON 序列化/反序列化的自定义配置。</p>
     *
     * @param converters 消息转换器列表
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 创建 Fastjson2 消息转换器
        FastJsonHttpMessageConverter converter = new FastJsonHttpMessageConverter();

        // 配置 Fastjson2 序列化/反序列化选项
        FastJsonConfig fastJsonConfig = new FastJsonConfig();

        // 配置日期格式为 yyyy-MM-dd HH:mm:ss
        fastJsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss");

        // 序列化配置：输出空值字段、格式化日期、消除循环引用
        fastJsonConfig.setWriterFeatures(
                JSONWriter.Feature.WriteMapNullValue,       // 输出值为 null 的字段
                JSONWriter.Feature.WriteNullListAsEmpty,    // List 为 null 时输出 []
                JSONWriter.Feature.WriteNullStringAsEmpty   // String 为 null 时输出 ""
        );

        // 反序列化配置：支持自动类型识别
        fastJsonConfig.setReaderFeatures(
                JSONReader.Feature.FieldBased,              // 基于字段进行反序列化
                JSONReader.Feature.SupportSmartMatch        // 智能匹配字段名（驼峰/下划线兼容）
        );

        converter.setFastJsonConfig(fastJsonConfig);

        // 设置支持的媒体类型
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.APPLICATION_JSON);
        mediaTypes.add(new MediaType("application", "json", StandardCharsets.UTF_8));
        converter.setSupportedMediaTypes(mediaTypes);

        // 将 Fastjson2 转换器添加到转换器列表的最前面（优先使用）
        converters.add(0, converter);
    }
}
