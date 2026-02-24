package com.example.digitalforum.repository;

import com.example.digitalforum.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    // 1. 获取所有帖子，按创建时间倒序（最新的在前面）
    // 对应 service: getAllPosts
    List<Post> findAllByOrderByCreatedAtDesc();

    // 2. 根据分类获取帖子，按时间倒序
    // 对应 service: getPostsByCategory
    List<Post> findByCategoryOrderByCreatedAtDesc(String category);

    // 3. 根据作者ID获取帖子，按时间倒序
    // 对应 service: getPostsByAuthor
    List<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    // 4. 搜索标题包含关键字的帖子，按时间倒序
    // 对应 service: searchPosts
    // 注意：Keyword 参数映射到 Entity 的 title 字段
    List<Post> findByTitleContainingOrderByCreatedAtDesc(String title);

    // 5. 根据作者ID获取帖子 (简单查询)
    // 对应 service: getPostsByUserId
    List<Post> findByAuthorId(Long authorId);

    // 6. 根据分类和子分类获取帖子
    List<Post> findByCategoryAndSubcategoryOrderByCreatedAtDesc(String category, String subcategory);

    // 7. 根据分类、子分类和型号获取帖子
    List<Post> findByCategoryAndSubcategoryAndModelOrderByCreatedAtDesc(String category, String subcategory, String model);

    List<Post> findTop200ByOrderByCreatedAtDesc();
    List<Post> findTop10ByOrderByViewCountDesc();

    @Query("SELECT p FROM Post p WHERE p.createdAt >= :since ORDER BY (p.viewCount + p.likeCount * 2 + p.commentCount) DESC")
    List<Post> findHotSince(@Param("since") LocalDateTime since, org.springframework.data.domain.Pageable pageable);
}