package com.makersacademy.acebook.repository;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;


public interface FriendshipRepository extends CrudRepository<Friendship, Long> {
    boolean existsByUserAndFriend(User user, User friend);
}
