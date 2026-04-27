package com.xuyiming.study_blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class StudyBlogApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudyBlogApplication.class, args);
	}

	/**
	 * 全局跨域配置
	 */
	@Bean
	public CorsFilter corsFilter() {
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		CorsConfiguration config = new CorsConfiguration();

		// 1. 允许哪些域名访问？ "*" 表示允许所有
		config.addAllowedOriginPattern("*");

		// 2. 允许哪些请求头？
		config.addAllowedHeader("*");

		// 3. 允许哪些请求方法？
		config.addAllowedMethod("*");

		// 4. 是否允许发送Cookie
		config.setAllowCredentials(true);

		source.registerCorsConfiguration("/**", config);
		return new CorsFilter(source);
	}

	/**
	 * 静态资源映射配置（用于显示图片）
	 * 访问路径：http://localhost:8080/api/uploads/xxx.jpg
	 * 实际路径：D:/blog_uploads/xxx.jpg
	 */
	@Configuration
	public class StaticResourceConfig implements WebMvcConfigurer {
		@Override
		public void addResourceHandlers(ResourceHandlerRegistry registry) {
			// "file:" 表示这是本地磁盘路径
			// 注意：Windows路径结尾最好加上斜杠 /
			registry.addResourceHandler("/api/uploads/**")
					.addResourceLocations("file:D:/blog_uploads/");
		}
	}
}