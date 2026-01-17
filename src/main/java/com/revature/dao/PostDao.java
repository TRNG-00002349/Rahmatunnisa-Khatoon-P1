package com.revature.dao;

import com.revature.model.Post;
import com.revature.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PostDao {

    public Post create(Post post) throws SQLException, Exception {
        String sql = "INSERT INTO posts (author_id, title, subtitle, body, status, published_at, read_time_minutes) " +
                "VALUES (?, ?, ?, ?, ?::text, ?, ?) RETURNING id, created_at, updated_at";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, post.getAuthorId());
            stmt.setString(2, post.getTitle());
            stmt.setString(3, post.getSubtitle());
            stmt.setString(4, post.getBody());
            stmt.setString(5, post.getStatus().name());

            if (post.getPublishedAt() != null) {
                stmt.setTimestamp(6, Timestamp.valueOf(post.getPublishedAt()));
            } else {
                stmt.setNull(6, Types.TIMESTAMP);
            }

            stmt.setObject(7, post.getReadTimeMinutes(), Types.INTEGER);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    post.setId(rs.getInt("id"));
                    post.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    post.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                }
            }
        }
        return post;
    }

    public Post findById(int id) throws SQLException, Exception {
        String sql = "SELECT * FROM posts WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPost(rs);
                }
            }
        }
        return null;
    }

    public List<Post> findAll(Map<String, String> filters) throws SQLException, Exception {
        StringBuilder sql = new StringBuilder("SELECT * FROM posts WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (filters != null) {
            if (filters.containsKey("userId")) {
                sql.append(" AND author_id = ?");
                params.add(Integer.parseInt(filters.get("userId")));
            }
            if (filters.containsKey("status")) {
                sql.append(" AND status = ?");
                params.add(filters.get("status"));
            }
            if (filters.containsKey("date")) {
                sql.append(" AND DATE(published_at) = ?");
                params.add(LocalDate.parse(filters.get("date")));
            }
        }

        sql.append(" ORDER BY created_at DESC");

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                List<Post> posts = new ArrayList<>();
                while (rs.next()) {
                    posts.add(mapRowToPost(rs));
                }
                return posts;
            }
        }
    }

    public Post update(Post post) throws SQLException, Exception {
        String sql = "UPDATE posts SET title = ?, subtitle = ?, body = ?, status = ?::text, " +
                "published_at = ?, read_time_minutes = ? WHERE id = ? RETURNING updated_at";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, post.getTitle());
            stmt.setString(2, post.getSubtitle());
            stmt.setString(3, post.getBody());
            stmt.setString(4, post.getStatus().name());

            if (post.getPublishedAt() != null) {
                stmt.setTimestamp(5, Timestamp.valueOf(post.getPublishedAt()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }

            stmt.setObject(6, post.getReadTimeMinutes(), Types.INTEGER);
            stmt.setInt(7, post.getId());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    post.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                }
            }
        }
        return post;
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM posts WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Post mapRowToPost(ResultSet rs) throws Exception {
        Post post = new Post();
        post.setId(rs.getInt("id"));
        post.setAuthorId(rs.getInt("author_id"));
        post.setTitle(rs.getString("title"));
        post.setSubtitle(rs.getString("subtitle"));
        post.setBody(rs.getString("body"));
        post.setStatus(com.revature.model.Post.PostStatus.valueOf(rs.getString("status")));

        Timestamp publishedAt = rs.getTimestamp("published_at");
        if (publishedAt != null) {
            post.setPublishedAt(publishedAt.toLocalDateTime());
        }

        Integer readTime = (Integer) rs.getObject("read_time_minutes");
        post.setReadTimeMinutes(readTime);

        post.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        post.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return post;
    }
}
