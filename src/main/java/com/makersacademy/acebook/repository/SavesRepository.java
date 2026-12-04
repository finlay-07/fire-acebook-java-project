package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Save;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SavesRepository extends CrudRepository<Save, Long> {

    boolean existsByUserIdAndPostId(Long userId, Long postId);

    Optional<Save> findByUserIdAndPostId(Long userId, Long postId);

    List<Save> findByUserId(Long userId);

    @Query("SELECT post FROM Post post WHERE post.id IN (SELECT save.postId FROM Save save WHERE save.userId = :userId)")
    List<Post> findSavedPostsByUserId(@Param("userId") Long userId);
    Long countByPostId(Long postId);
}
