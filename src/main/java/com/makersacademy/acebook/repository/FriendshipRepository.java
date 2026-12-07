package com.makersacademy.acebook.repository;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;


public interface FriendshipRepository extends CrudRepository<Friendship, Long> {
    boolean existsByUserAndFriend(User user, User friend);
    // gets all the users friendships
    List<Friendship> findByUser(User user);
    // one friendship is found between the two users
    List<Friendship> findByUserAndFriend(User user, User friend);
}
