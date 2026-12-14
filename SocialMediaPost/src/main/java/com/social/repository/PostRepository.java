package com.social.repository;

import com.social.model.Post;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Storage operations for posts, independent of a specific database. */
public interface PostRepository {

    /** Saves a new post. */
    void save(Post post);

    /** Returns the post with the given id, or an empty Optional if it does not exist. */
    Optional<Post> findById(UUID id);

    /** Returns all posts. */
    List<Post> findAll();

    /** Updates an existing post. Returns false if it does not exist. */
    boolean update(Post post);

    /** Deletes a post by id. Returns false if it does not exist. */
    boolean deleteById(UUID id);
}