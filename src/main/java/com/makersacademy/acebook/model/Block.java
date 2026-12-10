package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "BLOCKS")
@NoArgsConstructor
public class Block {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the person who clicked block
    @ManyToOne
    @JoinColumn(name = "blocker_id")
    private User blocker;

    // the person who got blocked
    @ManyToOne
    @JoinColumn(name = "blocked_id")
    private User blocked;

    public Block(User blocker, User blocked) {
        this.blocker = blocker;
        this.blocked = blocked;
    }
}
