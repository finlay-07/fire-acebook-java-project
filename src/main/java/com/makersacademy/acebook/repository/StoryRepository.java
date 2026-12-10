package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Story;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface StoryRepository extends CrudRepository<Story, Long> {

    // Fetch all active stories for the current user and their friends, ordered oldest-first for playback
    List<Story> findByUserInAndExpiresAtAfterOrderByCreatedAtAsc(List<User> users, LocalDateTime now);

    // Fetch active stories for a single user
    List<Story> findByUserAndExpiresAtAfterOrderByCreatedAtAsc(User user, LocalDateTime now);

    List<Story> findAllByUserIdOrderByCreatedAtDesc(Long user_id);

    boolean existsByUserAndExpiresAtAfter(User user, LocalDateTime now);


}