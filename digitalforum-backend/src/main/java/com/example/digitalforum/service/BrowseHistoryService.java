package com.example.digitalforum.service;

import com.example.digitalforum.entity.BrowseHistory;
import com.example.digitalforum.entity.Post;
import com.example.digitalforum.repository.BrowseHistoryRepository;
import com.example.digitalforum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BrowseHistoryService {
    @Autowired
    private BrowseHistoryRepository browseHistoryRepository;
    @Autowired
    private PostRepository postRepository;

    @Transactional
    public void record(Long userId, Long postId) {
        browseHistoryRepository.deleteByUserIdAndPostId(userId, postId);
        browseHistoryRepository.save(new BrowseHistory(userId, postId));
    }

    public List<Post> getHistory(Long userId) {
        List<Long> postIds = browseHistoryRepository.findPostIdsByUserId(userId, PageRequest.of(0, 50));
        Map<Long, Post> map = postRepository.findAllById(postIds)
                .stream().collect(Collectors.toMap(Post::getId, p -> p));
        return postIds.stream().map(map::get).filter(Objects::nonNull).collect(Collectors.toList());
    }
}
