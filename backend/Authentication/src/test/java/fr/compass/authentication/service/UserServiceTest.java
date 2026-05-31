package fr.compass.authentication.service;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.repository.UserRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        when(authService.verifyToken(header)).thenReturn(uid);
        when(userRepository.findByUid(uid)).thenReturn(expected);

        UserResponse actual = userService.getMe(header);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(userRepository).findByUid(uid);
    }

    @Test
    void updateReturnsUser() {
        String header = "Bearer token";
        String uid = "user123";
        UpdateRequest request = new UpdateRequest();
        UserResponse expected = new UserResponse();
        when(authService.verifyToken(header)).thenReturn(uid);
        when(userRepository.update(uid, request)).thenReturn(expected);

        UserResponse actual = userService.update(header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(userRepository).update(uid, request);
    }

    @Test
    void deleteExecutesSuccessfully() {
        String header = "Bearer token";
        String uid = "user123";
        when(authService.verifyToken(header)).thenReturn(uid);
        doNothing().when(userRepository).delete(uid);

        userService.delete(header);

        verify(authService).verifyToken(header);
        verify(userRepository).delete(uid);
    }

    @Test
    void secureMethodThrowsWhenAuthFails() {
        String header = "Bearer invalid";
        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> userService.getMe(header));
        verifyNoInteractions(userRepository);
    }
}