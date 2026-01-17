package com.revature.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.revature.model.User;

import java.util.Date;

public class JwtUtil {

    private static final String SECRET_KEY = "your-secret-key-change-this-in-production-make-it-long-and-random";

    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    private static final Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);

    public static String generateToken(User user) {
        return JWT.create()
                .withSubject(String.valueOf(user.getId()))
                .withClaim("userId", user.getId())
                .withClaim("username", user.getUsername())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(algorithm);
    }

    public static DecodedJWT validateToken(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(algorithm).build();
        return verifier.verify(token);
    }

    public static Integer getUserIdFromToken(String token) throws JWTVerificationException {
        DecodedJWT decodedJWT = validateToken(token);
        return decodedJWT.getClaim("userId").asInt();
    }

    public static String getUsernameFromToken(String token) throws JWTVerificationException {
        DecodedJWT decodedJWT = validateToken(token);
        return decodedJWT.getClaim("username").asString();
    }
}
