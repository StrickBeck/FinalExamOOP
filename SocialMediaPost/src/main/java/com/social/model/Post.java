package com.social.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** A post published by a user in a social media app. */
public final class Post {
    private static final int MAX_AUTHOR_LENGTH = 100;

    private final UUID id;
    private String author;
    private String content;
    private int likes;
    private final Instant createdAt;

    /** Creates a new post with a generated id, zero likes and the current time. */
    public Post(String author, String content) {
        // MongoDB stores dates with millisecond precision, so cut off the rest.
        this(UUID.randomUUID(), author, content, 0, Instant.now().truncatedTo(ChronoUnit.MILLIS));
    }

    /** Restores an existing post from a database. */
    public Post(UUID id, String author, String content, int likes, Instant createdAt) {
        this.id = id;
        this.createdAt = createdAt;
        setAuthor(author);
        setContent(content);
        setLikes(likes);
    }

    public UUID getId() { return id; }
    public String getAuthor() { return author; }
    public String getContent() { return content; }
    public int getLikes() { return likes; }
    public Instant getCreatedAt() { return createdAt; }

    public void setAuthor(String author) {
        if (author == null || author.isBlank() || author.length() > MAX_AUTHOR_LENGTH) {
            throw new IllegalArgumentException("Author must contain 1 to 100 characters");
        }
        this.author = author;
    }

    public void setContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content must not be empty");
        }
        this.content = content;
    }

    public void setLikes(int likes) {
        if (likes < 0) {
            throw new IllegalArgumentException("Likes must not be negative");
        }
        this.likes = likes;
    }

    @Override
    public String toString() {
        return "Post{id=%s, author='%s', content='%s', likes=%d, createdAt=%s}"
                .formatted(id, author, content, likes, createdAt);
    }
}