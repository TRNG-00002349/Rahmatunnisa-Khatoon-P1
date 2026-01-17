package com.revature.service;

import com.revature.dao.PostDao;
import com.revature.dto.CreatePostRequest;
import com.revature.dto.UpdatePostRequest;
import com.revature.exception.ResourceNotFoundException;
import com.revature.exception.UnauthorizedException;
import com.revature.exception.ValidationException;
import com.revature.model.Post;
import com.revature.model.Post.*;
import com.revature.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PostService {

    private final PostDao postDao;

    public PostService() {
        this.postDao = new PostDao();
    }

    public Post createPost(int userId, CreatePostRequest request) throws Exception {
        // Validating input
        ValidationUtil.validateNotEmpty(request.getTitle(), "Title");
        ValidationUtil.validateNotEmpty(request.getBody(), "Body");

        // Creating post
        Post post = new Post();
        post.setAuthorId(userId);
        post.setTitle(request.getTitle());
        post.setSubtitle(request.getSubtitle());
        post.setBody(request.getBody());
        post.setStatus(request.getStatus() != null ? request.getStatus() : PostStatus.DRAFT);

        int wordCount = request.getBody().split("\\s+").length;
        int readTime = Math.max(1, (int) Math.ceil(wordCount / 200.0));
        post.setReadTimeMinutes(readTime);

        if (post.getStatus() == PostStatus.PUBLISHED) {
            post.setPublishedAt(LocalDateTime.now());
        }

        return postDao.create(post);
    }

    public Post getPostById(int id) throws Exception {
        Post post = postDao.findById(id);
        if (post == null) {
            throw new ResourceNotFoundException("Post not found");
        }
        return post;
    }

    public List<Post> getAllPosts(Map<String, String> filters) throws Exception {
        return postDao.findAll(filters);
    }

    public Post updatePost(int postId, int userId, UpdatePostRequest request) throws Exception {
        Post existingPost = postDao.findById(postId);
        if (existingPost == null) {
            throw new ResourceNotFoundException("Post not found");
        }

        // Checking authorization
        if (!existingPost.getAuthorId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own posts");
        }

        // Validating input
        if (request.getTitle() != null) {
            ValidationUtil.validateNotEmpty(request.getTitle(), "Title");
            existingPost.setTitle(request.getTitle());
        }
        if (request.getBody() != null) {
            ValidationUtil.validateNotEmpty(request.getBody(), "Body");
            existingPost.setBody(request.getBody());

            int wordCount = request.getBody().split("\\s+").length;
            int readTime = Math.max(1, (int) Math.ceil(wordCount / 200.0));
            existingPost.setReadTimeMinutes(readTime);
        }
        if (request.getSubtitle() != null) {
            existingPost.setSubtitle(request.getSubtitle());
        }
        if (request.getStatus() != null) {
            existingPost.setStatus(request.getStatus());

            // Set published_at when changing to PUBLISHED
            if (request.getStatus() == PostStatus.PUBLISHED && existingPost.getPublishedAt() == null) {
                existingPost.setPublishedAt(LocalDateTime.now());
            }
        }

        return postDao.update(existingPost);
    }

    public void deletePost(int postId, int userId) throws Exception {
        Post post = postDao.findById(postId);
        if (post == null) {
            throw new ResourceNotFoundException("Post not found");
        }

        // Check authorization
        if (!post.getAuthorId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own posts");
        }

        postDao.delete(postId);
    }

    public Post publishPost(int postId, int userId) throws Exception {
        Post post = postDao.findById(postId);
        if (post == null) {
            throw new ResourceNotFoundException("Post not found");
        }

        // Check authorization
        if (!post.getAuthorId().equals(userId)) {
            throw new UnauthorizedException("You can only publish your own posts");
        }

        if (post.getStatus() == PostStatus.PUBLISHED) {
            throw new ValidationException("Post is already published");
        }

        post.setStatus(PostStatus.PUBLISHED);
        post.setPublishedAt(LocalDateTime.now());

        return postDao.update(post);
    }
}
