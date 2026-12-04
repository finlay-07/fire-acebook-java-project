package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SAVES")
@Getter
@Setter
@NoArgsConstructor
public class Save {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "post_id")
    private Long postId;

    public Save(Long id, Long user_id, Long post_id) {
        this.id = id;
        this.userId = user_id;
        this.postId = post_id;
    }

    public void setUser_id(Long user_id) {
        this.userId = user_id;
    }
}
