package com.revature.service;

import com.revature.dao.UserDao;
import com.revature.dto.AuthResponse;
import com.revature.dto.LoginRequest;
import com.revature.dto.RegisterRequest;
import com.revature.exception.AuthenticationException;
import com.revature.exception.DuplicateResourceException;
import com.revature.exception.ResourceNotFoundException;
import com.revature.model.User;
import com.revature.util.JwtUtil;
import com.revature.util.PasswordUtil;
import com.revature.util.ValidationUtil;

import java.util.List;
import java.util.Map;

public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    public User register(RegisterRequest request) {
        // Validate input
        ValidationUtil.validateUsername(request.getUsername());
        ValidationUtil.validateEmail(request.getEmail());
        ValidationUtil.validatePassword(request.getPassword());
        ValidationUtil.validateNotEmpty(request.getFirstName(), "First name");
        ValidationUtil.validateNotEmpty(request.getLastName(), "Last name");

        // Check for duplicates
        try {
            if (userDao.findByUsername(request.getUsername()) != null) {
                throw new DuplicateResourceException("Username already exists");
            }
            if (userDao.findByEmail(request.getEmail()) != null) {
                throw new DuplicateResourceException("Email already exists");
            }
        } catch (Exception e) {
            // Let custom RuntimeExceptions (like DuplicateResourceException) propagate
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while checking for duplicates", e);
        }

        // Creating user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(PasswordUtil.hashPassword(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setBio(request.getBio());

        try {
            return userDao.createUser(user);
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while creating user", e);
        }
    }

    public AuthResponse login(LoginRequest request) {
        try {
            User user = userDao.findByUsername(request.getUsername());

            if (user == null) {
                throw new AuthenticationException("Invalid username or password");
            }

            if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPasswordHash())) {
                throw new AuthenticationException("Invalid username or password");
            }

            String token = JwtUtil.generateToken(user);

            user.setPasswordHash(null);

            return new AuthResponse(token, user);
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error during login", e);
        }
    }

    public User getUserById(int id) {
        try {
            User user = userDao.findById(id);
            if (user == null) {
                throw new ResourceNotFoundException("User not found");
            }

            user.setPasswordHash(null);
            return user;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while retrieving user", e);
        }
    }

    public List<User> getAllUsers(Map<String, String> filters) {
        try {
            List<User> users = userDao.findAll(filters);

            users.forEach(user -> user.setPasswordHash(null));
            return users;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while retrieving users", e);
        }
    }

    public User updateUser(int id, User updatedUser) {
        try {
            User existingUser = userDao.findById(id);
            if (existingUser == null) {
                throw new ResourceNotFoundException("User not found");
            }

            if (updatedUser.getUsername() != null) {
                ValidationUtil.validateUsername(updatedUser.getUsername());

                // Check for duplicate username (excluding current user)
                User userWithUsername = userDao.findByUsername(updatedUser.getUsername());
                if (userWithUsername != null && !userWithUsername.getId().equals(id)) {
                    throw new DuplicateResourceException("Username already exists");
                }
                existingUser.setUsername(updatedUser.getUsername());
            }

            if (updatedUser.getEmail() != null) {
                ValidationUtil.validateEmail(updatedUser.getEmail());

                // Checking for duplicate email (excluding current user)
                User userWithEmail = userDao.findByEmail(updatedUser.getEmail());
                if (userWithEmail != null && !userWithEmail.getId().equals(id)) {
                    throw new DuplicateResourceException("Email already exists");
                }
                existingUser.setEmail(updatedUser.getEmail());
            }

            if (updatedUser.getFirstName() != null) {
                existingUser.setFirstName(updatedUser.getFirstName());
            }

            if (updatedUser.getLastName() != null) {
                existingUser.setLastName(updatedUser.getLastName());
            }

            if (updatedUser.getBio() != null) {
                existingUser.setBio(updatedUser.getBio());
            }

            User updated = userDao.update(existingUser);
            updated.setPasswordHash(null);
            return updated;
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while updating user", e);
        }
    }

    public void deleteUser(int id) {
        try {
            User user = userDao.findById(id);
            if (user == null) {
                throw new ResourceNotFoundException("User not found");
            }
            userDao.delete(id);
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Database error while deleting user", e);
        }
    }

}
