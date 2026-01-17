package com.revature.middleware;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.revature.util.JwtUtil;
import io.javalin.http.Context;
import io.javalin.http.Handler;

import java.util.Map;

public class AuthenticationMiddleware implements Handler {

    @Override
    public void handle(Context ctx) throws Exception {
        // Extract Authorization header
        String authHeader = ctx.header("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            ctx.status(401).json(Map.of("error",
                    "Missing or invalid Authorization header. Expected: Authorization: Bearer <token>"));
            return;
        }

        // Extract token (remove "Bearer " prefix)
        String token = authHeader.substring(7);

        try {
            // Validate token and extract userId
            Integer userId = JwtUtil.getUserIdFromToken(token);

            // Set userId in context for downstream handlers
            ctx.attribute("userId", userId);

        } catch (JWTVerificationException e) {
            ctx.status(401).json(Map.of("error", "Invalid or expired token: " + e.getMessage()));
        }
    }
}
