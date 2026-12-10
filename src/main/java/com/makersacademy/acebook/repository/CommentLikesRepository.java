package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.CommentLike;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CommentLikesRepository extends CrudRepository<CommentLike, Long> {
    Optional<CommentLike> findByUserIdAndCommentId(Long userId, Long commentId);

    List<CommentLike> findByUserId(Long userId);

    List<CommentLike> findByCommentId(Long commentId);

    Long countByCommentId(Long commentId);
}
