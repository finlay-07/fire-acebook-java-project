package com.makersacademy.acebook.model;


import jakarta.persistence.*;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Entity
@Table(name = "LIKES")
@Getter
@Setter
@NoArgsConstructor
public class Likes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer user_id;
    private Integer post_id;
    private boolean likes;


    public Likes(Long id, Integer user_id, Integer post_id, boolean likes) {
        this.id = id;
        this.user_id = user_id;
        this.post_id = post_id;
        this.likes = likes;
    }

}

