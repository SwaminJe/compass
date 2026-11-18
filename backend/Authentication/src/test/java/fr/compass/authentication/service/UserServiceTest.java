package fr.compass.authentication.service;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private UserService userService;

    @Test
    void getBannedUsersReturnsBannedUsers() {
        List<UserResponse> expected = List.of(UserResponse.builder().uid("uid_banned").role("banned").build());
        when(userRepository.findBanned()).thenReturn(expected);

        List<UserResponse> actual = userService.getBannedUsers("Bearer admin");

        assertEquals(expected, actual);
        verify(authService).verifyAdmin("Bearer admin");
    }

    @Test
    void getBannedUsersThrowsWhenNotAdmin() {
        when(authService.verifyAdmin("Bearer user"))
                .thenThrow(new WebApplicationException("Access denied: Admin role required", 403));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> userService.getBannedUsers("Bearer user"));

        assertEquals(403, ex.getResponse().getStatus());
        verify(userRepository, never()).findBanned();
    }

    @Test
    void banThrows400WhenAdminBansThemself() {
        when(authService.verifyAdmin("Bearer admin")).thenReturn("uid_admin");

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> userService.ban("Bearer admin", "uid_admin"));

        assertEquals(400, ex.getResponse().getStatus());
        verify(userRepository, never()).ban(any());
    }

    @Test
    void banThrows409WhenTargetIsAdmin() {
        when(authService.verifyAdmin("Bearer admin")).thenReturn("uid_admin");
        when(userRepository.findByUid("uid_other_admin"))
                .thenReturn(UserResponse.builder().uid("uid_other_admin").role("admin").build());

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> userService.ban("Bearer admin", "uid_other_admin"));

        assertEquals(409, ex.getResponse().getStatus());
        verify(userRepository, never()).ban(any());
    }

    @Test
    void loginThrows403WhenAccountBanned() {
        LoginRequest request = new LoginRequest();
        when(userRepository.login(request)).thenReturn(LoginResponse.builder().uid("uid_banned").role("banned").build());

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.login(request));

        assertEquals(403, ex.getResponse().getStatus());
    }

    @Test
    void refreshThrows403WhenAccountBanned() {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("token123");
        when(userRepository.refresh("token123")).thenReturn(LoginResponse.builder().uid("uid_banned").role("banned").build());

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.refresh(request));

        assertEquals(403, ex.getResponse().getStatus());
    }

    @Test
    void registerReturnsUser() {
        RegisterRequest request = new RegisterRequest();
        UserResponse expected = new UserResponse();
        when(userRepository.create(request)).thenReturn(expected);

        UserResponse actual = userService.register(request);

        assertEquals(expected, actual);
        verify(userRepository).create(request);
    }

    @Test
    void loginReturnsResponse() {
        LoginRequest request = new LoginRequest();
        LoginResponse expected = new LoginResponse();
        when(userRepository.login(request)).thenReturn(expected);

        LoginResponse actual = userService.login(request);

        assertEquals(expected, actual);
        verify(userRepository).login(request);
    }

    @Test
    void createAnonymousReturnsResponse() {
        LoginResponse expected = new LoginResponse();
        when(userRepository.createAnonymous()).thenReturn(expected);

        LoginResponse actual = userService.createAnonymous();

        assertEquals(expected, actual);
        verify(userRepository).createAnonymous();
    }

    @Test
    void sendPasswordResetTrimsEmail() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("  user@example.com ");

        userService.sendPasswordReset(request);

        verify(userRepository).sendPasswordResetEmail("user@example.com");
    }

    @Test
    void sendPasswordResetRejectsBlankEmail() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("   ");

        WebApplicationException exception =
                assertThrows(WebApplicationException.class, () -> userService.sendPasswordReset(request));

        assertEquals(400, exception.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void refreshReturnsResponse() {
        RefreshRequest request = mock(RefreshRequest.class);
        LoginResponse expected = new LoginResponse();
        when(request.getRefreshToken()).thenReturn("token123");
        when(userRepository.refresh("token123")).thenReturn(expected);

        LoginResponse actual = userService.refresh(request);

        assertEquals(expected, actual);
        verify(userRepository).refresh("token123");
    }

    @Test
    void convertAnonymousReturnsResponse() {
        RegisterRequest request = new RegisterRequest();
        LoginResponse expected = new LoginResponse();
        String header = "Bearer token";
        when(userRepository.convertAnonymous(header, request)).thenReturn(expected);

        LoginResponse actual = userService.convertAnonymous(header, request);

        assertEquals(expected, actual);
        verify(userRepository).convertAnonymous(header, request);
    }

    @Test
    void getMeReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UserResponse expected = new UserResponse();
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        when(userRepository.findByUid(uid)).thenReturn(expected);

        UserResponse actual = userService.getMe(header);

        assertEquals(expected, actual);
        verify(authService).verifyNotBanned(header);
        verify(userRepository).findByUid(uid);
    }

    @Test
    void updateReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UpdateRequest request = new UpdateRequest();
        UserResponse expected = new UserResponse();
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        when(userRepository.update(uid, request)).thenReturn(expected);

        UserResponse actual = userService.update(header, request);

        assertEquals(expected, actual);
        verify(authService).verifyNotBanned(header);
        verify(userRepository).update(uid, request);
    }

    @Test
    void updateWithValidProfilePicturesReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        when(authService.verifyNotBanned(header)).thenReturn(uid);

        for (String picture : List.of(
                dataUrl("jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}),
                dataUrl("png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A}),
                dataUrl("webp", "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII)))) {
            UpdateRequest request = new UpdateRequest();
            request.setProfilePicture(picture);
            UserResponse expected = new UserResponse();
            when(userRepository.update(uid, request)).thenReturn(expected);

            UserResponse actual = userService.update(header, request);

            assertEquals(expected, actual);
            verify(userRepository).update(uid, request);
        }
    }

    @Test
    void updateWithEmptyProfilePictureReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UpdateRequest request = new UpdateRequest();
        request.setProfilePicture("");
        UserResponse expected = new UserResponse();
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        when(userRepository.update(uid, request)).thenReturn(expected);

        UserResponse actual = userService.update(header, request);

        assertEquals(expected, actual);
        verify(userRepository).update(uid, request);
    }

    @Test
    void updateWithValidProfileFieldsReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UpdateRequest request = new UpdateRequest();
        request.setDescription("Étudiant en informatique");
        request.setBirthDate("2002-05-14");
        request.setGender("femme");
        request.setCurrentJobPosition("Développeuse backend");
        UserResponse expected = new UserResponse();
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        when(userRepository.update(uid, request)).thenReturn(expected);

        UserResponse actual = userService.update(header, request);

        assertEquals(expected, actual);
        verify(userRepository).update(uid, request);
    }

    @Test
    void updateThrows400WhenProfilePictureNotDataUrl() {
        assertProfilePictureRejected("https://example.com/avatar.jpg");
    }

    @Test
    void updateThrows400WhenProfilePictureTypeNotAllowed() {
        assertProfilePictureRejected(dataUrl("gif", "GIF89a".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    void updateThrows400WhenProfilePictureNotBase64() {
        assertProfilePictureRejected("data:image/png;base64,not*base64!");
    }

    @Test
    void updateThrows400WhenProfilePictureTooLarge() {
        byte[] bytes = new byte[200 * 1024 + 1];
        bytes[0] = (byte) 0xFF;
        bytes[1] = (byte) 0xD8;
        bytes[2] = (byte) 0xFF;
        assertProfilePictureRejected(dataUrl("jpeg", bytes));
    }

    @Test
    void updateThrows400WhenProfilePictureContentDoesNotMatchType() {
        assertProfilePictureRejected(dataUrl("png", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}));
    }

    @Test
    void updateWithEmptyProfileFieldsReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UpdateRequest request = new UpdateRequest();
        request.setDescription("");
        request.setBirthDate("");
        request.setGender("");
        request.setCurrentJobPosition("");
        UserResponse expected = new UserResponse();
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        when(userRepository.update(uid, request)).thenReturn(expected);

        UserResponse actual = userService.update(header, request);

        assertEquals(expected, actual);
        verify(userRepository).update(uid, request);
    }

    @Test
    void updateThrows400WhenDescriptionTooLong() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setDescription("a".repeat(501));
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateThrows400WhenCurrentJobPositionTooLong() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setCurrentJobPosition("a".repeat(51));
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateThrows400WhenGenderInvalid() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setGender("inconnu");
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateThrows400WhenBirthDateMalformed() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setBirthDate("14/05/2002");
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateThrows400WhenBirthDateInFuture() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setBirthDate(LocalDate.now().plusDays(1).toString());
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }

    @Test
    void deleteExecutesSuccessfully() {
        String header = "Bearer token";
        String uid = "user123";
        when(authService.verifyNotBanned(header)).thenReturn(uid);
        doNothing().when(userRepository).delete(uid);

        userService.delete(header);

        verify(authService).verifyNotBanned(header);
        verify(userRepository).delete(uid);
    }

    @Test
    void secureMethodThrowsWhenAuthFails() {
        String header = "Bearer invalid";
        when(authService.verifyNotBanned(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> userService.getMe(header));
        verifyNoInteractions(userRepository);
    }

    private String dataUrl(String type, byte[] bytes) {
        return "data:image/" + type + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private void assertProfilePictureRejected(String picture) {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        request.setProfilePicture(picture);
        when(authService.verifyNotBanned(header)).thenReturn("user123");

        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> userService.update(header, request));

        assertEquals(400, ex.getResponse().getStatus());
        verifyNoInteractions(userRepository);
    }
}