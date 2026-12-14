package com.social.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import com.social.model.Post;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Stores posts in the MongoDB collection "posts". */
public class MongoPostRepository implements PostRepository {
    private final MongoCollection<Document> collection;

    public MongoPostRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public void save(Post post) {
        try {
            collection.insertOne(toDocument(post));
        } catch (MongoException e) {
            throw new RepositoryException("Could not save the post", e);
        }
    }

    @Override
    public Optional<Post> findById(UUID id) {
        try {
            return Optional.ofNullable(collection.find(byId(id)).first()).map(this::toPost);
        } catch (MongoException e) {
            throw new RepositoryException("Could not read the post", e);
        }
    }

    @Override
    public List<Post> findAll() {
        try {
            List<Post> posts = new ArrayList<>();
            for (Document document : collection.find().sort(Sorts.descending("created_at"))) {
                posts.add(toPost(document));
            }
            return posts;
        } catch (MongoException e) {
            throw new RepositoryException("Could not read the posts", e);
        }
    }

    @Override
    public boolean update(Post post) {
        try {
            return collection.replaceOne(byId(post.getId()), toDocument(post)).getMatchedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Could not update the post", e);
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        try {
            return collection.deleteOne(byId(id)).getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Could not delete the post", e);
        }
    }

    private Document byId(UUID id) {
        return new Document("_id", id.toString());
    }

    /** Converts a Post object to a MongoDB document. */
    private Document toDocument(Post post) {
        return new Document("_id", post.getId().toString())
                .append("author", post.getAuthor())
                .append("content", post.getContent())
                .append("likes", post.getLikes())
                .append("created_at", Date.from(post.getCreatedAt()));
    }

    /** Converts a MongoDB document to a Post object. */
    private Post toPost(Document document) {
        return new Post(
                UUID.fromString(document.getString("_id")),
                document.getString("author"),
                document.getString("content"),
                document.getInteger("likes"),
                document.getDate("created_at").toInstant());
    }
}
