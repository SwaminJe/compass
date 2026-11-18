package fr.compass.authentication.service;

import fr.compass.authentication.client.BrevoClient;
import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Base64;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {

    private static final int PROFILE_PICTURE_MAX_BYTES = 200 * 1024;
    private static final Pattern PROFILE_PICTURE_PATTERN = Pattern.compile("^data:image/(jpeg|png|webp);base64,(.+)$");
    private static final int DESCRIPTION_MAX_LENGTH = 500;
    private static final int JOB_POSITION_MAX_LENGTH = 50;
    private static final List<String> GENDERS = List.of("homme", "femme", "autre");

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
        return rejectBanned(userRepository.login(request));
    }

    public LoginResponse createAnonymous() {
        return userRepository.createAnonymous();
    }

    public LoginResponse refresh(RefreshRequest request) {
        return rejectBanned(userRepository.refresh(request.getRefreshToken()));
    }

    private LoginResponse rejectBanned(LoginResponse response) {
        if (AuthService.BANNED_ROLE.equals(response.getRole())) {
            throw AuthService.accountBanned();
        }
        return response;
    }

    public void sendPasswordReset(ResetPasswordRequest request) {
        String email = request == null || request.getEmail() == null ? "" : request.getEmail().trim();
        if (email.isEmpty()) {
            throw new WebApplicationException("Email is required", 400);
        }
        userRepository.sendPasswordResetEmail(email);
    }

    public LoginResponse convertAnonymous(String authHeader, RegisterRequest request) {
        return userRepository.convertAnonymous(authHeader, request);
    }

    public UserResponse getMe(String authHeader) {
        String uid = authService.verifyNotBanned(authHeader);
        return userRepository.findByUid(uid);
    }

    public UserResponse update(String authHeader, UpdateRequest request) {
        String uid = authService.verifyNotBanned(authHeader);
        if (request.getProfilePicture() != null && !request.getProfilePicture().isBlank()) {
            validateProfilePicture(request.getProfilePicture());
        }
        validateProfileFields(request);
        return userRepository.update(uid, request);
    }

    public void delete(String authHeader) {
        String uid = authService.verifyNotBanned(authHeader);
        userRepository.delete(uid);
    }

    public UserResponse ban(String authHeader, String targetUid) {
        String adminUid = authService.verifyAdmin(authHeader);
        if (adminUid.equals(targetUid)) {
            throw new WebApplicationException("You cannot ban your own account", 400);
        }
        String targetRole = userRepository.findByUid(targetUid).getRole();
        if ("admin".equals(targetRole)) {
            throw new WebApplicationException("An admin account cannot be banned", 409);
        }
        boolean alreadyBanned = "banned".equals(targetRole);
        UserResponse user = userRepository.ban(targetUid);

        if (!alreadyBanned) {
            String name = user.getDisplayName() != null ? user.getDisplayName() : "";
            brevoClient.sendTemplate(targetUid, user.getEmail(), user.getDisplayName(), accountBannedTemplateId, Map.of("RECIPIENT_NAME", name));
        }

        return user;
    }

    public List<UserResponse> getBannedUsers(String authHeader) {
        authService.verifyAdmin(authHeader);
        return userRepository.findBanned();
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
    // Empty strings are allowed: they clear the field
    private void validateProfileFields(UpdateRequest request) {
        if (request.getDescription() != null && request.getDescription().length() > DESCRIPTION_MAX_LENGTH) {
            throw new WebApplicationException("Description must be at most " + DESCRIPTION_MAX_LENGTH + " characters", 400);
        }

        if (request.getCurrentJobPosition() != null && request.getCurrentJobPosition().length() > JOB_POSITION_MAX_LENGTH) {
            throw new WebApplicationException("Current job position must be at most " + JOB_POSITION_MAX_LENGTH + " characters", 400);
        }

        if (request.getGender() != null && !request.getGender().isBlank() && !GENDERS.contains(request.getGender())) {
            throw new WebApplicationException("Gender must be one of " + GENDERS, 400);
        }

        if (request.getBirthDate() != null && !request.getBirthDate().isBlank()) {
            LocalDate birthDate;
            try {
                birthDate = LocalDate.parse(request.getBirthDate());
            } catch (DateTimeParseException e) {
                throw new WebApplicationException("Birth date must use the YYYY-MM-DD format", 400);
            }
            if (birthDate.isAfter(LocalDate.now())) {
                throw new WebApplicationException("Birth date cannot be in the future", 400);
            }
        }
    }
}