package com.makersacademy.acebook.repository;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface FriendshipRepository extends CrudRepository<Friendship, Long> {
    boolean existsByUserAndFriend(User user, User friend);
    // gets all the users friendships
    List<Friendship> findByUser(User user);
    // one friendship is found between the two users
    List<Friendship> findByUserAndFriend(User user, User friend);
    // will get a user's friendships with a certain status
    List<Friendship> findByUserAndStatus(User user, String status);
    // gets requests sent to a user
    List<Friendship> findByFriendAndStatus( User friend, String status);

    @Query("SELECT f.user FROM Friendship f WHERE f.friend = :user AND f.status = 'accepted'")
    List<User> findAcceptedFriendsFromRequests(@Param("user") User user);

    @Query("SELECT f.friend FROM Friendship f WHERE f.user = :user AND f.status = 'accepted'")
    List<User> findAcceptedFriends(@Param("user") User user);


}
