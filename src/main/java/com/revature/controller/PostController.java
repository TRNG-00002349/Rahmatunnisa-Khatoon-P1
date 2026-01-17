package com.revature.controller;

import com.revature.dto.CreatePostRequest;
import com.revature.dto.UpdatePostRequest;
import com.revature.model.Post;
import com.revature.service.PostService;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostController {

    private final PostService postService;

    public PostController() {
        this.postService = new PostService();
    }

    public void createPost(Context ctx) {
        try {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Authentication required"));
                return;
            }
            CreatePostRequest request = ctx.bodyAsClass(CreatePostRequest.class);
            Post post = postService.createPost(userId, request);
            ctx.status(201).json(post);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void getPostById(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Post post = postService.getPostById(id);
            ctx.json(post);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid post ID format. ID must be a number."));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void getAllPosts(Context ctx) {
        try {
            Map<String, String> filters = new HashMap<>();

            if (ctx.queryParam("userId") != null) {
                filters.put("userId", ctx.queryParam("userId"));
            }
            if (ctx.queryParam("status") != null) {
                filters.put("status", ctx.queryParam("status"));
            }
            if (ctx.queryParam("date") != null) {
                filters.put("date", ctx.queryParam("date"));
            }

            List<Post> posts = postService.getAllPosts(filters.isEmpty() ? null : filters);
            ctx.json(posts);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void updatePost(Context ctx) {
        try {
            int postId = Integer.parseInt(ctx.pathParam("id"));
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Authentication required"));
                return;
            }
            UpdatePostRequest request = ctx.bodyAsClass(UpdatePostRequest.class);
            Post post = postService.updatePost(postId, userId, request);
            ctx.json(post);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid post ID format. ID must be a number."));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void deletePost(Context ctx) {
        try {
            int postId = Integer.parseInt(ctx.pathParam("id"));
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Authentication required"));
                return;
            }
            postService.deletePost(postId, userId);
            ctx.status(204);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid post ID format. ID must be a number."));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void publishPost(Context ctx) {
        try {
            int postId = Integer.parseInt(ctx.pathParam("id"));
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Authentication required"));
                return;
            }
            Post post = postService.publishPost(postId, userId);
            ctx.json(post);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid post ID format. ID must be a number."));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
