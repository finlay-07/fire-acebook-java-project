package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends CrudRepository<Post, Long>, PagingAndSortingRepository<Post, Long> {
public List<Post> findAllByOrderByIdDesc();
List<Post> findByUserIdAndDraftFalse(Long userId);
Page<Post> findByUserAndDraftTrue(User user, Pageable pageable);
Page<Post> findAllByDraftFalse(Pageable pageable);
List<Post> findByUserIdAndDraftTrue(Long userId);
Optional<Post> findByTitle(String title);
List<Post> findByUserId(Long userId);


// public List<Post> findByContentContainingIgnoreCaseOrderByIdDesc(String keyword);
// List<Post> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByIdDesc(String title, String content);

@Query("""
SELECT post FROM Post post 
WHERE (
:keyword = ''
OR LOWER(post.title) LIKE 
LOWER(CONCAT('%', :keyword, '%'))
OR LOWER(post.content) LIKE
LOWER(CONCAT('%', :keyword, '%'))
)
AND (
:username = ''
OR LOWER(post.user.username) LIKE
LOWER(CONCAT('%', :username, '%'))
)

AND post.draft = false
ORDER BY post.id DESC """)

List<Post> searchPosts(@Param("keyword") String keyword, @Param("username") String username);


}
