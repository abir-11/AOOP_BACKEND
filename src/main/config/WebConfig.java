package config; // package adjusted to match folder structure (src/main/config)

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Paths;
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // প্রজেক্টের সব এপিআই রুটের জন্য CORS এলাউ করা হলো
                .allowedOrigins("http://localhost:3000") // ফ্রন্টএন্ড Next.js এর ইউআরএল
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // যে মেথডগুলো এলাউড
                .allowedHeaders("*") // সব ধরনের হেডার এলাউড
                .allowCredentials(true);
    }
   @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // প্রজেক্টের রুট ডিরেক্টরির অ্যাবসোলিউট পাথ নেওয়া হচ্ছে
        String uploadPath = Paths.get("uploads").toAbsolutePath().toUri().toString();
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath); // যেমন: "file:/C:/your-project/uploads/"
    }
}