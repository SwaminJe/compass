package fr.compass.authentication.service;

import fr.compass.authentication.client.BrevoClient;
import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

    @Inject
    AuthService authService;

    @Inject
    BrevoClient brevoClient;

    @ConfigProperty(name = "mail.template.account-banned")
    Optional<Long> accountBannedTemplateId;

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
        boolean alreadyBanned = "banned".equals(userRepository.findByUid(targetUid).getRole());
        UserResponse user = userRepository.ban(targetUid);

        if (!alreadyBanned) {
            String name = user.getDisplayName() != null ? user.getDisplayName() : "";
            brevoClient.sendTemplate(targetUid, user.getEmail(), user.getDisplayName(), accountBannedTemplateId, Map.of("RECIPIENT_NAME", name));
        }

        return user;
    }

    public UserResponse unban(String authHeader, String targetUid) {
        authService.verifyAdmin(authHeader);
        return userRepository.unban(targetUid);
    }
}