package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "POSTS")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User user;

    public Post() {}

    public Post(String content) {
        this.content = content;
    }

}
