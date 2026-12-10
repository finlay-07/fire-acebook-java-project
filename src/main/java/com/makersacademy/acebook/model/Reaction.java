package com.makersacademy.acebook.model;

// the fixed set of reactions; to add or remove one, change this list
public enum Reaction {
    THUMBS_UP("👍", "Thumbs up"),
    HEART("❤️", "Love"),
    LAUGH("😂", "Haha"),
    WOW("😮", "Wow"),
    SAD("😢", "Sad"),
    ANGRY("😡", "Angry"),
    DOLPHIN("🐬", "Dolphin"),
    THUMBS_DOWN("👎", "Thumbs down"),
    JOKER("🃏", "Joker");

    private final String emoji;
    private final String label;

    Reaction(String emoji, String label) {
        this.emoji = emoji;
        this.label = label;
    }

    public String getEmoji() { return emoji; }
    public String getLabel() { return label; }
}
