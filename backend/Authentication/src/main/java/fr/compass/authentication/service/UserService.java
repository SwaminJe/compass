package fr.compass.authentication.service;

import fr.compass.authentication.client.BrevoClient;
import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {

    private static final int PROFILE_PICTURE_MAX_BYTES = 200 * 1024;
    private static final Pattern PROFILE_PICTURE_PATTERN = Pattern.compile("^data:image/(jpeg|png|webp);base64,(.+)$");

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
        if (request.getProfilePicture() != null && !request.getProfilePicture().isBlank()) {
            validateProfilePicture(request.getProfilePicture());
        }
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

    // Expects a data URL (data:image/<type>;base64,<data>), resized by the frontend beforehand
    private void validateProfilePicture(String profilePicture) {
        Matcher matcher = PROFILE_PICTURE_PATTERN.matcher(profilePicture);
        if (!matcher.matches()) {
            throw new WebApplicationException("Profile picture must be a jpeg, png or webp data URL", 400);
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(matcher.group(2));
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException("Profile picture is not valid base64", 400);
        }

        if (bytes.length > PROFILE_PICTURE_MAX_BYTES) {
            throw new WebApplicationException("Profile picture must be at most " + PROFILE_PICTURE_MAX_BYTES / 1024 + " KB", 400);
        }

        if (!hasImageSignature(matcher.group(1), bytes)) {
            throw new WebApplicationException("Profile picture content does not match its type", 400);
        }
    }

    // Checks the file signature so that arbitrary content cannot be stored as an image
    private boolean hasImageSignature(String type, byte[] bytes) {
        return switch (type) {
            case "jpeg" -> matchesAt(bytes, 0, 0xFF, 0xD8, 0xFF);
            case "png" -> matchesAt(bytes, 0, 0x89, 0x50, 0x4E, 0x47);
            case "webp" -> matchesAt(bytes, 0, 'R', 'I', 'F', 'F') && matchesAt(bytes, 8, 'W', 'E', 'B', 'P');
            default -> false;
        };
    }

    private boolean matchesAt(byte[] bytes, int offset, int... signature) {
        if (bytes.length < offset + signature.length) return false;
        for (int i = 0; i < signature.length; i++) {
            if ((bytes[offset + i] & 0xFF) != signature[i]) return false;
        }
        return true;
    }
}