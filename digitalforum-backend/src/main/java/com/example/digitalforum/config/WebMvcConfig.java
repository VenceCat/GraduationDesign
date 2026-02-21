package com.example.digitalforum.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired private AccessLogInterceptor accessLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accessLogInterceptor)
            .addPathPatterns("/api/**")
            .excludePathPatterns("/api/admin/**");
    }

    @Value("${file.upload-dir:./uploads/avatars}")
    private String uploadDir;

    @Value("${file.post-image-dir:./uploads/post-images}")
    private String postImageDir;

    // ✅ 同样改为项目根目录
    private String getRealPath() {
        if (uploadDir.startsWith("./") || uploadDir.startsWith(".\\")) {
            String projectDir = System.getProperty("user.dir");
            return projectDir + File.separator + uploadDir.substring(2);
        }
        return uploadDir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 头像静态资源映射
        String realPath = getRealPath();
        File dir = new File(realPath);
        String absolutePath = dir.getAbsolutePath();

        String location;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            location = "file:///" + absolutePath.replace("\\", "/") + "/";
        } else {
            location = "file://" + absolutePath + "/";
        }

        System.out.println("头像存储路径: " + absolutePath);
        System.out.println("静态资源映射: " + location);

        registry.addResourceHandler("/avatars/**")
                .addResourceLocations(location);

        // 帖子图片静态资源映射
        String postImagePath = getPostImagePath();
        File postImageDirFile = new File(postImagePath);
        String postImageAbsolutePath = postImageDirFile.getAbsolutePath();

        String postImageLocation;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            postImageLocation = "file:///" + postImageAbsolutePath.replace("\\", "/") + "/";
        } else {
            postImageLocation = "file://" + postImageAbsolutePath + "/";
        }

        System.out.println("帖子图片存储路径: " + postImageAbsolutePath);
        System.out.println("帖子图片静态资源映射: " + postImageLocation);

        registry.addResourceHandler("/post-images/**")
                .addResourceLocations(postImageLocation);

        // 设备图片静态资源映射
        String deviceImageAbsPath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "device-images";
        String deviceImageLocation = System.getProperty("os.name").toLowerCase().contains("win")
            ? "file:///" + deviceImageAbsPath.replace("\\", "/") + "/"
            : "file://" + deviceImageAbsPath + "/";
        registry.addResourceHandler("/device-images/**").addResourceLocations(deviceImageLocation);
    }

    private String getPostImagePath() {
        if (postImageDir.startsWith("./") || postImageDir.startsWith(".\\")) {
            String projectDir = System.getProperty("user.dir");
            return projectDir + File.separator + postImageDir.substring(2);
        }
        return postImageDir;
    }
}