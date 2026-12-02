package com.makersacademy.acebook.model;

import com.google.errorprone.annotations.InlineMeValidationDisabled;
import jakarta.persistence.*;
import lombok.*;
@Data
@Entity
@Table(name = "FRIENDSHIPS")
@NoArgsConstructor
public class Friendship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User userFriend;

    public Friendship(User user, User userFriend) {
        this.user = user;
        this.userFriend = userFriend;
    }
}

