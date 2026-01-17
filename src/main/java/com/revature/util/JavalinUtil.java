package com.revature.util;

import com.revature.controller.PostController;
import com.revature.controller.SocialController;
import com.revature.controller.UserController;
import com.revature.exception.AuthenticationException;
import com.revature.exception.DuplicateResourceException;
import com.revature.exception.ResourceNotFoundException;
import com.revature.exception.UnauthorizedException;
import com.revature.exception.ValidationException;
import com.revature.middleware.AuthenticationMiddleware;
import io.javalin.Javalin;

import java.util.Map;

public class JavalinUtil {

    private static Javalin app;

    public static Javalin startServer() {

        app = Javalin.create();

        // Configure exception handlers
        app.exception(DuplicateResourceException.class, (e, ctx) -> {
            ctx.status(409).json(Map.of("error", e.getMessage()));
        });

        app.exception(ResourceNotFoundException.class, (e, ctx) -> {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        });

        app.exception(AuthenticationException.class, (e, ctx) -> {
            ctx.status(401).json(Map.of("error", e.getMessage()));
        });

        app.exception(ValidationException.class, (e, ctx) -> {
            ctx.status(400).json(Map.of("error", e.getMessage()));
        });

        app.exception(UnauthorizedException.class, (e, ctx) -> {
            ctx.status(403).json(Map.of("error", e.getMessage()));
        });

        // Initialize controllers and middleware
        UserController userController = new UserController();
        PostController postController = new PostController();
        SocialController socialController = new SocialController();
        AuthenticationMiddleware authMiddleware = new AuthenticationMiddleware();

        // Apply authentication middleware to protected routes
        app.before("/users/{id}", ctx -> {
            String method = ctx.method().toString();
            if (method.equals("PUT") || method.equals("DELETE")) {
                authMiddleware.handle(ctx);
            }
        });

        app.before("/posts", ctx -> {
            if (ctx.method().toString().equals("POST")) {
                authMiddleware.handle(ctx);
            }
        });

        app.before("/posts/{id}", ctx -> {
            String method = ctx.method().toString();
            if (method.equals("PUT") || method.equals("DELETE")) {
                authMiddleware.handle(ctx);
            }
        });

        app.before("/posts/{id}/publish", authMiddleware);
        app.before("/users/{id}/follows/{followId}", authMiddleware);

        // Public routes (no authentication required)
        app.post("/users/register", userController::register);
        app.post("/users/login", userController::login);
        app.get("/users/{id}", userController::getUserById);
        app.get("/users", userController::getAllUsers);
        app.get("/posts/{id}", postController::getPostById);
        app.get("/posts", postController::getAllPosts);
        app.get("/users/{id}/follows", socialController::getFollowing);

        // Protected routes (authentication applied via before() filters)
        app.put("/users/{id}", userController::updateUser);
        app.delete("/users/{id}", userController::deleteUser);
        app.post("/posts", postController::createPost);
        app.put("/posts/{id}", postController::updatePost);
        app.delete("/posts/{id}", postController::deletePost);
        app.post("/posts/{id}/publish", postController::publishPost);
        app.post("/users/{id}/follows/{followId}", socialController::followUser);
        app.delete("/users/{id}/follows/{followId}", socialController::unfollowUser);

        app.start(8081);
        return app;
    }
}
