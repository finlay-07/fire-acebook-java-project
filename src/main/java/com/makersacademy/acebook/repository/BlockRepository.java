package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Block;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BlockRepository extends CrudRepository<Block, Long> {
    // checks if one user has blocked another
    boolean existsByBlockerAndBlocked(User blocker, User blocked);

    // gets everyone a user has blocked
    List<Block> findByBlocker(User blocker);

    // finds the block between two users
    List<Block> findByBlockerAndBlocked(User blocker, User blocked);
}