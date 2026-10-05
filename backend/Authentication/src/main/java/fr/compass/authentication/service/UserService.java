package fr.compass.authentication.service;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

    @Inject
    AuthService authService;

    public UserResponse register(RegisterRequest request) {
        return userRepository.create(request);
    }

    public LoginResponse login(LoginRequest request) {
        return userRepository.login(request);
    }

    public LoginResponse createAnonymous() {
        return userRepository.createAnonymous();
    }

    public LoginResponse refresh(RefreshRequest request) {
        return userRepository.refresh(request.getRefreshToken());
    }

    public LoginResponse convertAnonymous(String authHeader, RegisterRequest request) {
        return userRepository.convertAnonymous(authHeader, request);
    }

    public UserResponse getMe(String authHeader) {
        String uid = authService.verifyToken(authHeader);
        return userRepository.findByUid(uid);
    }

    public UserResponse update(String authHeader, UpdateRequest request) {
        String uid = authService.verifyToken(authHeader);
        return userRepository.update(uid, request);
    }

    public void delete(String authHeader) {
        String uid = authService.verifyToken(authHeader);
        userRepository.delete(uid);
    }

    public UserResponse ban(String authHeader, String targetUid) {
        authService.verifyAdmin(authHeader);
        return userRepository.ban(targetUid);
    }

    public UserResponse unban(String authHeader, String targetUid) {
        authService.verifyAdmin(authHeader);
        return userRepository.unban(targetUid);
    }
}