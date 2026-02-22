package com.example.digitalforum.controller;

import com.example.digitalforum.entity.User;
import com.example.digitalforum.entity.Post;
import com.example.digitalforum.repository.CommentRepository;
import com.example.digitalforum.repository.NotificationRepository;
import com.example.digitalforum.service.BrowseHistoryService;
import com.example.digitalforum.service.LevelService;
import com.example.digitalforum.service.UserService;
import com.example.digitalforum.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @Autowired
    private LevelService levelService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${file.upload-dir:./uploads/avatars}")
    private String uploadDir;

    // ✅ 修改为项目根目录
    private String getRealUploadPath() {
        String path;
        if (uploadDir.startsWith("./") || uploadDir.startsWith(".\\")) {
            // 使用项目根目录（System.getProperty("user.dir")）
            String projectDir = System.getProperty("user.dir");
            path = projectDir + File.separator + uploadDir.substring(2); // 去掉前面的 ./ 或 .\
        } else {
            path = uploadDir;
        }
        return path;
    }

    // ==================== 原有接口保持不变 ====================

    @GetMapping("/test")
    public Map<String, Object> test() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "后端连接成功！");
        return result;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            User newUser = userService.register(user);
            result.put("code", 200);
            result.put("message", "注册成功");
            result.put("data", newUser);
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginForm) {
        Map<String, Object> result = new HashMap<>();
        try {
            String username = loginForm.get("username");
            String password = loginForm.get("password");
            User user = userService.login(username, password);
            result.put("code", 200);
            result.put("message", "登录成功");
            result.put("data", user);
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/info")
    public Map<String, Object> getUserInfo(@RequestParam Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.findById(id);
            if (user == null) {
                result.put("code", 404);
                result.put("message", "用户不存在");
                return result;
            }
            user.setPassword(null);
            result.put("code", 200);
            result.put("data", user);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/user/update")
    @Transactional
    public Map<String, Object> updateUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (user.getId() == null) {
                result.put("code", 400);
                result.put("message", "用户ID不能为空");
                return result;
            }

            User existingUser = userService.findById(user.getId());
            if (existingUser == null) {
                result.put("code", 404);
                result.put("message", "用户不存在");
                return result;
            }

            // 记录旧的用户名和头像，用于判断是否需要更新帖子
            String oldUsername = existingUser.getUsername();
            String oldAvatar = existingUser.getAvatar();

            if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
                if (userService.existsByUsername(user.getUsername())) {
                    result.put("code", 400);
                    result.put("message", "用户名已被占用");
                    return result;
                }
                existingUser.setUsername(user.getUsername());
            }

            if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
                if (userService.existsByEmail(user.getEmail())) {
                    result.put("code", 400);
                    result.put("message", "邮箱已被注册");
                    return result;
                }
                existingUser.setEmail(user.getEmail());
            }

            if (user.getAvatar() != null) {
                existingUser.setAvatar(user.getAvatar());
            }

            // 同步更新该用户的所有帖子的作者信息
            boolean usernameChanged = !existingUser.getUsername().equals(oldUsername);
            boolean avatarChanged = oldAvatar != null && existingUser.getAvatar() != null
                && !existingUser.getAvatar().equals(oldAvatar);

            if (usernameChanged || avatarChanged) {
                try {
                    List<Post> userPosts = postService.getPostsByUserId(existingUser.getId());
                    for (Post post : userPosts) {
                        if (usernameChanged) {
                            post.setAuthorName(existingUser.getUsername());
                        }
                        if (avatarChanged) {
                            post.setAuthorAvatar(existingUser.getAvatar());
                        }
                        postService.updatePost(post);
                    }
                    if (avatarChanged) {
                        commentRepository.updateAvatarByAuthorId(existingUser.getId(), existingUser.getAvatar());
                        notificationRepository.updateAvatarByActorId(existingUser.getId(), existingUser.getAvatar());
                    }
                } catch (Exception e) {
                    System.err.println("更新帖子作者信息失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            User updatedUser = userService.updateUser(existingUser);

            // 创建一个新的对象用于返回（不包含密码）
            User safeUser = new User();
            safeUser.setId(updatedUser.getId());
            safeUser.setUsername(updatedUser.getUsername());
            safeUser.setEmail(updatedUser.getEmail());
            safeUser.setAvatar(updatedUser.getAvatar());
            safeUser.setCreatedAt(updatedUser.getCreatedAt());

            result.put("code", 200);
            result.put("message", "更新成功");
            result.put("data", safeUser);

        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败：" + e.getMessage());
        }
        return result;
    }

    @PatchMapping("/user/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        Long id = Long.valueOf(body.get("id"));
        User user = userService.findById(id);
        if (user == null) { result.put("code", 404); result.put("message", "用户不存在"); return result; }
        if (!passwordEncoder.matches(body.get("oldPassword"), user.getPassword())) {
            result.put("code", 400); result.put("message", "原密码错误"); return result;
        }
        user.setPassword(passwordEncoder.encode(body.get("newPassword")));
        userService.updateUser(user);
        result.put("code", 200); result.put("message", "密码修改成功");
        return result;
    }

    @GetMapping("/history/user/{userId}")
    public Map<String, Object> getUserHistory(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", browseHistoryService.getHistory(userId));
        return result;
    }

    @GetMapping("/user/level/{userId}")
    public Map<String, Object> getUserLevel(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", levelService.getUserLevel(userId));
        return result;
    }

    /**
     * 上传头像（存储在项目根目录）
     */
    @PostMapping("/user/upload-avatar")
    public Map<String, Object> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            // ✅ 获取项目根目录下的路径
            String realUploadPath = getRealUploadPath();
            System.out.println("上传路径: " + realUploadPath);

            if (file.isEmpty()) {
                result.put("code", 400);
                result.put("message", "文件不能为空");
                return result;
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                result.put("code", 400);
                result.put("message", "只能上传图片文件");
                return result;
            }

            if (file.getSize() > 2 * 1024 * 1024) {
                result.put("code", 400);
                result.put("message", "文件大小不能超过2MB");
                return result;
            }

            // 创建目录（在项目根目录下）
            File dir = new File(realUploadPath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (!created) {
                    result.put("code", 500);
                    result.put("message", "创建目录失败，请检查项目目录权限：" + realUploadPath);
                    return result;
                }
            }

            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = originalName.substring(originalName.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + ext;
            File dest = new File(dir, fileName);

            // 保存文件
            file.transferTo(dest);
            System.out.println("文件保存成功: " + dest.getAbsolutePath());

            String avatarUrl = "/avatars/" + fileName;
            result.put("code", 200);
            result.put("message", "上传成功");
            result.put("data", avatarUrl);

        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            result.put("code", 500);
            result.put("message", "上传失败：" + errorMsg);
        }
        return result;
    }
}