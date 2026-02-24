package com.example.digitalforum.service;

import com.example.digitalforum.entity.Post;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    // 创建帖子
    public Post createPost(Post post) {
        return postRepository.save(post);
    }

    // 获取所有帖子
    public List<Post> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    // 根据ID获取帖子
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    // 根据分类获取帖子
    public List<Post> getPostsByCategory(String category) {
        return postRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    // 根据作者获取帖子 (旧方法，为了兼容性保留)
    public List<Post> getPostsByAuthor(Long authorId) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }

    // 搜索帖子
    public List<Post> searchPosts(String keyword) {
        return postRepository.findByTitleContainingOrderByCreatedAtDesc(keyword);
    }

    // 增加浏览量
    public void incrementViewCount(Long id) {
        Optional<Post> postOpt = postRepository.findById(id);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            post.setViewCount(post.getViewCount() + 1);
            postRepository.save(post);
        }
    }

    // 删除帖子
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    // 更新帖子
    public Post updatePost(Post post) {
        return postRepository.save(post);
    }

    // ========== 关键修复：添加这个缺失的方法 ==========
    public List<Post> getPostsByUserId(Long userId) {
        // 这里调用的是 Repository 的 findByAuthorId 方法
        return postRepository.findByAuthorId(userId);
    }

    // 根据分类和子分类获取帖子
    public List<Post> getPostsByCategoryAndSubcategory(String category, String subcategory) {
        return postRepository.findByCategoryAndSubcategoryOrderByCreatedAtDesc(category, subcategory);
    }

    // 根据分类、子分类和型号获取帖子
    public List<Post> getPostsByModel(String category, String subcategory, String model) {
        return postRepository.findByCategoryAndSubcategoryAndModelOrderByCreatedAtDesc(category, subcategory, model);
    }

    public List<Post> getHotSince(LocalDateTime since, int limit) {
        return postRepository.findHotSince(since, PageRequest.of(0, limit));
    }
}