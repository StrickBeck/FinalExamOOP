package com.social.repository;

import com.social.model.Post;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Stores posts in the PostgreSQL table "posts". */
public class PostgresPostRepository implements PostRepository {
    private static final String INSERT =
            "INSERT INTO posts (id, author, content, likes, created_at) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID =
            "SELECT id, author, content, likes, created_at FROM posts WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT id, author, content, likes, created_at FROM posts ORDER BY created_at DESC";
    private static final String UPDATE =
            "UPDATE posts SET author = ?, content = ?, likes = ? WHERE id = ?";
    private static final String DELETE =
            "DELETE FROM posts WHERE id = ?";

    private final DataSource dataSource;

    public PostgresPostRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Post post) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setObject(1, post.getId());
            statement.setString(2, post.getAuthor());
            statement.setString(3, post.getContent());
            statement.setInt(4, post.getLikes());
            statement.setObject(5, post.getCreatedAt().atOffset(ZoneOffset.UTC));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Could not save the post", e);
        }
    }

    @Override
    public Optional<Post> findById(UUID id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setObject(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(toPost(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not read the post", e);
        }
    }

    @Override
    public List<Post> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet row = statement.executeQuery()) {
            List<Post> posts = new ArrayList<>();
            while (row.next()) {
                posts.add(toPost(row));
            }
            return posts;
        } catch (SQLException e) {
            throw new RepositoryException("Could not read the posts", e);
        }
    }

    @Override
    public boolean update(Post post) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, post.getAuthor());
            statement.setString(2, post.getContent());
            statement.setInt(3, post.getLikes());
            statement.setObject(4, post.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Could not update the post", e);
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setObject(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Could not delete the post", e);
        }
    }

    /** Converts the current table row to a Post object. */
    private Post toPost(ResultSet row) throws SQLException {
        return new Post(
                row.getObject("id", UUID.class),
                row.getString("author"),
                row.getString("content"),
                row.getInt("likes"),
                row.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}