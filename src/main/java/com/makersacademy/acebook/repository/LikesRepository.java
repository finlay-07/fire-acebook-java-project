package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Likes;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface LikesRepository extends CrudRepository<Likes, Long> {

    boolean existsByUserIdAndPostId(Long userId, Long postId);

    Optional<Likes> findByUserIdAndPostId(Long userId, Long postId);

    List<Likes> findByUserId(Long userId);
    // List<Likes> findByPostId(Long postId);

    Long countByPostId(Long postId);
}
