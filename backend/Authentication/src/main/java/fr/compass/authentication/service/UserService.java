package fr.compass.authentication.service;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

    public UserResponse register(RegisterRequest request) {
        return userRepository.create(request);
    }

    public LoginResponse login(LoginRequest request) {
        return userRepository.login(request);
    }

    public UserResponse getUser(String uid) {
        return userRepository.findByUid(uid);
    }

    public UserResponse update(String uid, UpdateRequest request) {
        return userRepository.update(uid, request);
    }

    public void delete(String uid) {
        userRepository.delete(uid);
    }
}