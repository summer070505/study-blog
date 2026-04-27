package com.xuyiming.study_blog.config; // 记得改成你自己的包名

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final ObjectMapper objectMapper;

    // 构造器注入 ObjectMapper (Spring Boot 默认已经配置好了这个)
    public WebMvcConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 扩展消息转换器
     * 解决 application/octet-stream 无法转换为 JSON 对象的问题
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 1. 创建一个 Jackson 的消息转换器
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();

        // 2. 设置它支持 application/octet-stream 类型
        // 这样当 Spring 遇到二进制流时，也会尝试用 Jackson 去解析 JSON
        converter.setSupportedMediaTypes(List.of(
                org.springframework.http.MediaType.APPLICATION_OCTET_STREAM
        ));

        // 3. 把这个转换器加到列表的最前面（优先级最高）
        converters.add(0, converter);
    }
}