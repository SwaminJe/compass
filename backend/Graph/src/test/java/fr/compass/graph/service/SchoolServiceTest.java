package fr.compass.graph.service;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.repository.SchoolGraphRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolServiceTest {

    @Mock
    private SchoolGraphRepository schoolRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private SchoolService schoolService;

    @Test
    void createReturnsSchool() {
        String header = "Bearer token";
        SchoolRequest request = new SchoolRequest();
        SchoolResponse expected = new SchoolResponse();

        when(authService.verifyToken(header)).thenReturn("uid123");
        when(schoolRepository.create(request)).thenReturn(expected);

        SchoolResponse actual = schoolService.create(header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(schoolRepository).create(request);
    }

    @Test
    void createThrowsWhenAuthFails() {
        String header = "Bearer invalid";
        SchoolRequest request = new SchoolRequest();

        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> schoolService.create(header, request));
        verifyNoInteractions(schoolRepository);
    }

    @Test
    void findAllReturnsCollection() {
        Collection<SchoolResponse> expected = List.of(new SchoolResponse());
        when(schoolRepository.findAll()).thenReturn(expected);

        Collection<SchoolResponse> actual = schoolService.findAll();

        assertEquals(expected, actual);
        verify(schoolRepository).findAll();
    }

    @Test
    void findByIdReturnsSchool() {
        String id = "1";
        SchoolResponse expected = new SchoolResponse();
        when(schoolRepository.findById(id)).thenReturn(expected);

        SchoolResponse actual = schoolService.findById(id);

        assertEquals(expected, actual);
        verify(schoolRepository).findById(id);
    }

    @Test
    void updateStatsReturnsSchool() {
        String id = "1";
        String header = "Bearer token";
        SchoolRequest request = mock(SchoolRequest.class);
        SchoolResponse expected = new SchoolResponse();

        when(request.getRatingAvg()).thenReturn(4.2F);
        when(request.getReviewCount()).thenReturn(25);
        when(authService.verifyToken(header)).thenReturn("uid123");
        when(schoolRepository.updateStats(id, 4.2F, 25)).thenReturn(expected);

        SchoolResponse actual = schoolService.updateStats(id, header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(schoolRepository).updateStats(id, 4.2F, 25);
    }

    @Test
    void updateStatsThrowsWhenAuthFails() {
        String id = "1";
        String header = "Bearer invalid";
        SchoolRequest request = new SchoolRequest();

        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> schoolService.updateStats(id, header, request));
        verifyNoInteractions(schoolRepository);
    }
}