package com.revature.dao;

import com.revature.model.Follow;
import com.revature.model.User;
import com.revature.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FollowDao {

    public Follow create(int followerId, int followingId) throws SQLException, Exception {
        String sql = "INSERT INTO follows (follower_id, following_id) VALUES (?, ?) RETURNING created_at";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, followerId);
            stmt.setInt(2, followingId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Follow follow = new Follow();
                    follow.setFollowerId(followerId);
                    follow.setFollowingId(followingId);
                    follow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return follow;
                }
            }
        }
        return null;
    }

    public void delete(int followerId, int followingId) throws SQLException, Exception {
        String sql = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, followerId);
            stmt.setInt(2, followingId);
            stmt.executeUpdate();
        }
    }

    public List<User> getFollowing(int userId) throws SQLException, Exception {
        String sql = "SELECT u.* FROM users u " +
                "INNER JOIN follows f ON u.id = f.following_id " +
                "WHERE f.follower_id = ? " +
                "ORDER BY f.created_at DESC";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<User> following = new ArrayList<>();
                while (rs.next()) {
                    following.add(mapRowToUser(rs));
                }
                return following;
            }
        }
    }

    public boolean isFollowing(int followerId, int followingId) throws SQLException, Exception {
        String sql = "SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, followerId);
            stmt.setInt(2, followingId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setBio(rs.getString("bio"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return user;
    }
}
