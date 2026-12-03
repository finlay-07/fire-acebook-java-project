package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "comments")
@Getter
@Setter

public class Comment {
    @Id // primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing the id column
    private Long Id;

    @Column(nullable = false, columnDefinition = "text") // Requires non-null text matching the "text" column in SQL
    private String content;

    @ManyToOne(optional = false)  // many comments can be part of one post
    @JoinColumn(name = "post_id", nullable = false)  // foreign key
    private Post post;

    @ManyToOne // many comments can be written by one user
    @JoinColumn(name = "user_id") // foreign key
    private User user;

    @CreationTimestamp // filled in automatically when the comment is first saved
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // no arg constructor need for some reason
    public Comment() {}

    // needed for making a new comment
    public Comment(String content, Post post, User user) {
        this.content = content;
        this.post = post;
        this.user = user;
    }
}