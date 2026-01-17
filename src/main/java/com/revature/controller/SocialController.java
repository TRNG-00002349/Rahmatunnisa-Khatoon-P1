package com.revature.controller;

import com.revature.model.User;
import com.revature.service.SocialService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

public class SocialController {

    private final SocialService socialService;

    public SocialController() {
        this.socialService = new SocialService();
    }

    public void followUser(Context ctx) {
        int followerId = ctx.attribute("userId");
        int followingId = Integer.parseInt(ctx.pathParam("followId"));

        socialService.followUser(followerId, followingId);
        ctx.status(201).json(Map.of("message", "Successfully followed user"));
    }

    public void unfollowUser(Context ctx) {
        int followerId = ctx.attribute("userId");
        int followingId = Integer.parseInt(ctx.pathParam("followId"));

        socialService.unfollowUser(followerId, followingId);
        ctx.status(204);
    }

    public void getFollowing(Context ctx) {
        int userId = Integer.parseInt(ctx.pathParam("id"));
        List<User> following = socialService.getFollowing(userId);
        ctx.json(following);
    }
}
