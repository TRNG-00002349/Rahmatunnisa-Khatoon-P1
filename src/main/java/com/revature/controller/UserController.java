package com.revature.controller;

import com.revature.dto.AuthResponse;
import com.revature.dto.LoginRequest;
import com.revature.dto.RegisterRequest;
import com.revature.model.User;
import com.revature.service.UserService;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserController {

    private final UserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    public void register(Context ctx) {
        RegisterRequest request = ctx.bodyAsClass(RegisterRequest.class);
        User user = userService.register(request);
        user.setPasswordHash(null);
        ctx.status(201).json(user);
    }

    public void login(Context ctx) {
        LoginRequest request = ctx.bodyAsClass(LoginRequest.class);
        AuthResponse response = userService.login(request);
        ctx.json(response);
    }

    public void getUserById(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            User user = userService.getUserById(id);
            ctx.json(user);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid user ID format. ID must be a number."));
        }
    }

    public void getAllUsers(Context ctx) {
        Map<String, String> filters = new HashMap<>();

        if (ctx.queryParam("username") != null) {
            filters.put("username", ctx.queryParam("username"));
        }
        if (ctx.queryParam("email") != null) {
            filters.put("email", ctx.queryParam("email"));
        }
        if (ctx.queryParam("firstName") != null) {
            filters.put("firstName", ctx.queryParam("firstName"));
        }
        if (ctx.queryParam("lastName") != null) {
            filters.put("lastName", ctx.queryParam("lastName"));
        }

        List<User> users = userService.getAllUsers(filters.isEmpty() ? null : filters);
        ctx.json(users);
    }

    public void updateUser(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Integer authenticatedUserId = ctx.attribute("userId");

            // Users can only update their own account (if authentication is enabled)
            if (authenticatedUserId != null && id != authenticatedUserId) {
                ctx.status(403).json(Map.of("error", "You can only update your own account"));
                return;
            }

            User updatedData = ctx.bodyAsClass(User.class);
            User user = userService.updateUser(id, updatedData);
            ctx.json(user);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid user ID format. ID must be a number."));
        }
    }

    public void deleteUser(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Integer authenticatedUserId = ctx.attribute("userId");

            // Users can only delete their own account (if authentication is enabled)
            if (authenticatedUserId != null && id != authenticatedUserId) {
                ctx.status(403).json(Map.of("error", "You can only delete your own account"));
                return;
            }

            userService.deleteUser(id);
            ctx.status(204);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid user ID format. ID must be a number."));
        }
    }

}
