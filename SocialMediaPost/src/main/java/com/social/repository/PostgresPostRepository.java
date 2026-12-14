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
    private final DataSource dataSource;

    public PostgresPostRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Post post) {
        execute("INSERT INTO posts (id, author, content, likes, created_at) VALUES (?, ?, ?, ?, ?)",
                post.getId(), post.getAuthor(), post.getContent(), post.getLikes(),
                post.getCreatedAt().atOffset(ZoneOffset.UTC));
    }

    @Override
    public Optional<Post> findById(UUID id) {
        return query("SELECT * FROM posts WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Post> findAll() {
        return query("SELECT * FROM posts ORDER BY created_at DESC");
    }

    @Override
    public boolean update(Post post) {
        return execute("UPDATE posts SET author = ?, content = ?, likes = ? WHERE id = ?",
                post.getAuthor(), post.getContent(), post.getLikes(), post.getId()) > 0;
    }

    @Override
    public boolean deleteById(UUID id) {
        return execute("DELETE FROM posts WHERE id = ?", id) > 0;
    }

    /** Runs INSERT, UPDATE or DELETE and returns the number of changed rows. */
    private int execute(String sql, Object... values) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement, values);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Could not save the changes", e);
        }
    }

    /** Runs SELECT and returns the posts it found. */
    private List<Post> query(String sql, Object... values) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement, values);
            ResultSet row = statement.executeQuery();
            List<Post> posts = new ArrayList<>();
            while (row.next()) {
                posts.add(toPost(row));
            }
            return posts;
        } catch (SQLException e) {
            throw new RepositoryException("Could not read the posts", e);
        }
    }

    /** Puts the values in place of the question marks in the SQL text. */
    private void setValues(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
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
