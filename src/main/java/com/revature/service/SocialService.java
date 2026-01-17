package com.revature.service;

import com.revature.dao.FollowDao;
import com.revature.dao.UserDao;
import com.revature.exception.DuplicateResourceException;
import com.revature.exception.ResourceNotFoundException;
import com.revature.exception.ValidationException;
import com.revature.model.User;

import java.util.List;

public class SocialService {
    private final FollowDao followDao;
    private final UserDao userDao;

    public SocialService() {
        this.followDao = new FollowDao();
        this.userDao = new UserDao();
    }

    public void followUser(int followerId, int followingId) {
        try {
            // Validating users exist
            User follower = userDao.findById(followerId);
            if (follower == null) {
                throw new ResourceNotFoundException("Follower user not found");
            }

            User following = userDao.findById(followingId);
            if (following == null) {
                throw new ResourceNotFoundException("User to follow not found");
            }

            // Validating not following self
            if (followerId == followingId) {
                throw new ValidationException("You cannot follow yourself");
            }

            // Checking if already following
            if (followDao.isFollowing(followerId, followingId)) {
                throw new DuplicateResourceException("You are already following this user");
            }

            followDao.create(followerId, followingId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to follow user", e);
        }
    }

    public void unfollowUser(int followerId, int followingId) {
        try {
            // Validating users exist
            User follower = userDao.findById(followerId);
            if (follower == null) {
                throw new ResourceNotFoundException("Follower user not found");
            }

            User following = userDao.findById(followingId);
            if (following == null) {
                throw new ResourceNotFoundException("User to unfollow not found");
            }

            // Checking if actually following
            if (!followDao.isFollowing(followerId, followingId)) {
                throw new ResourceNotFoundException("You are not following this user");
            }

            followDao.delete(followerId, followingId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to unfollow user", e);
        }
    }

    public List<User> getFollowing(int userId) {
        try {
            // Validating user exists
            User user = userDao.findById(userId);
            if (user == null) {
                throw new ResourceNotFoundException("User not found");
            }

            List<User> following = followDao.getFollowing(userId);

            following.forEach(u -> u.setPasswordHash(null));
            return following;
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve following list", e);
        }
    }
}
