package com.example.digitalforum.controller;

import com.example.digitalforum.entity.Post;
import com.example.digitalforum.service.AiService;
import com.example.digitalforum.service.BrowseHistoryService;
import com.example.digitalforum.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许跨域请求 (关键！)
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @Autowired
    private AiService aiService;

    @Value("${file.post-image-dir:./uploads/post-images}")
    private String postImageDir;

    private String getRealUploadPath() {
        String path;
        if (postImageDir.startsWith("./") || postImageDir.startsWith(".\\")) {
            String projectDir = System.getProperty("user.dir");
            path = projectDir + File.separator + postImageDir.substring(2);
        } else {
            path = postImageDir;
        }
        return path;
    }

    // 获取用户发布的帖子 (配合 UserCenter "我的发布")
    @GetMapping("/posts/user/{userId}")
    public Map<String, Object> getPostsByUserId(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Post> posts = postService.getPostsByUserId(userId);
            result.put("code", 200);
            result.put("data", posts);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取列表失败");
        }
        return result;
    }

    // 创建帖子
    @PostMapping("/posts")
    public Map<String, Object> createPost(@RequestBody Post post) {
        Map<String, Object> result = new HashMap<>();
        try {
            Post newPost = postService.createPost(post);
            result.put("code", 200);
            result.put("message", "发布成功");
            result.put("data", newPost);
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "发布失败: " + e.getMessage());
        }
        return result;
    }

    // 获取所有帖子
    @GetMapping("/posts")
    public Map<String, Object> getAllPosts() {
        Map<String, Object> result = new HashMap<>();
        List<Post> posts = postService.getAllPosts();
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // 根据ID获取帖子详情
    @GetMapping("/posts/{id}")
    public Map<String, Object> getPostById(@PathVariable Long id,
                                           @RequestParam(required = false) Long userId) {
        Map<String, Object> result = new HashMap<>();
        Optional<Post> postOpt = postService.getPostById(id);

        if (postOpt.isPresent()) {
            postService.incrementViewCount(id);
            if (userId != null) {
                browseHistoryService.record(userId, id);
            }
            result.put("code", 200);
            result.put("data", postOpt.get());
        } else {
            result.put("code", 404);
            result.put("message", "帖子不存在");
        }
        return result;
    }

    // 根据分类获取帖子
    @GetMapping("/posts/category/{category}")
    public Map<String, Object> getPostsByCategory(@PathVariable String category) {
        Map<String, Object> result = new HashMap<>();
        List<Post> posts = postService.getPostsByCategory(category);
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // 根据分类和子分类获取帖子
    @GetMapping("/posts/category/{category}/subcategory/{subcategory}")
    public Map<String, Object> getPostsByCategoryAndSubcategory(
            @PathVariable String category,
            @PathVariable String subcategory) {
        Map<String, Object> result = new HashMap<>();
        List<Post> posts = postService.getPostsByCategoryAndSubcategory(category, subcategory);
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // 根据分类、子分类和型号获取帖子
    @GetMapping("/posts/category/{category}/subcategory/{subcategory}/model/{model}")
    public Map<String, Object> getPostsByModel(
            @PathVariable String category,
            @PathVariable String subcategory,
            @PathVariable String model) {
        Map<String, Object> result = new HashMap<>();
        List<Post> posts = postService.getPostsByModel(category, subcategory, model);
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // 搜索帖子
    @GetMapping("/posts/search")
    public Map<String, Object> searchPosts(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        List<Post> posts = postService.searchPosts(keyword);
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // 删除帖子
    @DeleteMapping("/posts/{id}")
    public Map<String, Object> deletePost(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            postService.deletePost(id);
            result.put("code", 200);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "删除失败");
        }
        return result;
    }

    // 更新帖子
    @PutMapping("/posts/{id}")
    public Map<String, Object> updatePost(@PathVariable Long id, @RequestBody Post post) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 先获取原帖子，保留作者信息和统计数据
            Optional<Post> existingPostOpt = postService.getPostById(id);
            if (!existingPostOpt.isPresent()) {
                result.put("code", 404);
                result.put("message", "帖子不存在");
                return result;
            }

            Post existingPost = existingPostOpt.get();

            // 只更新允许修改的字段
            existingPost.setTitle(post.getTitle());
            existingPost.setContent(post.getContent());
            existingPost.setCategory(post.getCategory());
            existingPost.setCategoryName(post.getCategoryName());
            existingPost.setImages(post.getImages());

            // 保留原有的作者信息、统计数据和时间戳
            // authorId, authorName, authorAvatar 不变
            // viewCount, likeCount, commentCount 不变
            // createdAt 不变，updatedAt 会自动更新

            Post updatedPost = postService.updatePost(existingPost);
            result.put("code", 200);
            result.put("message", "更新成功");
            result.put("data", updatedPost);
        } catch (Exception e) {
            result.put("code", 400);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    // 今日热门帖子
    @GetMapping("/posts/hot-today")
    public Map<String, Object> getHotToday() {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        List<Post> posts = postService.getHotSince(since, 10);
        result.put("code", 200);
        result.put("data", posts);
        return result;
    }

    // AI摘要
    @GetMapping("/posts/{id}/summary")
    public Map<String, Object> getSummary(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Optional<Post> postOpt = postService.getPostById(id);
        if (!postOpt.isPresent()) {
            result.put("code", 404);
            result.put("message", "帖子不存在");
            return result;
        }
        Post post = postOpt.get();
        String summary = aiService.summarize(post.getTitle(), post.getContent());
        result.put("code", 200);
        result.put("data", summary);
        return result;
    }

    /**
     * 上传帖子图片
     */
    @PostMapping("/posts/upload-image")
    public Map<String, Object> uploadPostImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            String realUploadPath = getRealUploadPath();
            System.out.println("帖子图片上传路径: " + realUploadPath);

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

            if (file.getSize() > 5 * 1024 * 1024) {
                result.put("code", 400);
                result.put("message", "文件大小不能超过5MB");
                return result;
            }

            // 创建目录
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
            System.out.println("帖子图片保存成功: " + dest.getAbsolutePath());

            String imageUrl = "/post-images/" + fileName;
            result.put("code", 200);
            result.put("message", "上传成功");
            result.put("data", imageUrl);

        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            result.put("code", 500);
            result.put("message", "上传失败：" + errorMsg);
        }
        return result;
    }
}