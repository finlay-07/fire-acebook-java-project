package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="comment_likes")
@Getter
@Setter
@NoArgsConstructor
public class CommentLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id")
    private Long userId;

    @Column(name="comment_id")
    private Long commentId;

    // the db will store the first word, e.g. "DOLPHIN", not the emoji, which avoids some storage problems
    @Enumerated(EnumType.STRING)
    private Reaction reaction;

    public CommentLike(Long userId, Long commentId, Reaction reaction) {
        this.userId = userId;
        this.commentId = commentId;
        this.reaction = reaction;
    }
}
