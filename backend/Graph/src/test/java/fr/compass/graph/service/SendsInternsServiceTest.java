package fr.compass.graph.service;

import fr.compass.graph.dto.SendsInternsRequest;
import fr.compass.graph.dto.SendsInternsResponse;
import fr.compass.graph.repository.SendsInternsRepository;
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
class SendsInternsServiceTest {

    @Mock
    private SendsInternsRepository sendsInternsRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private SendsInternsService sendsInternsService;

    @Test
    void createReturnsResponse() {
        String header = "Bearer token";
        SendsInternsRequest request = new SendsInternsRequest();
        SendsInternsResponse expected = new SendsInternsResponse();

        when(authService.verifyToken(header)).thenReturn("uid123");
        when(sendsInternsRepository.create(request)).thenReturn(expected);

        SendsInternsResponse actual = sendsInternsService.create(header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(sendsInternsRepository).create(request);
    }

    @Test
    void createThrowsWhenAuthFails() {
        String header = "Bearer invalid";
        SendsInternsRequest request = new SendsInternsRequest();

        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> sendsInternsService.create(header, request));
        verifyNoInteractions(sendsInternsRepository);
    }

    @Test
    void findByCompanyReturnsCollection() {
        String id = "1";
        Collection<SendsInternsResponse> expected = List.of(new SendsInternsResponse());
        when(sendsInternsRepository.findByCompany(id)).thenReturn(expected);

        Collection<SendsInternsResponse> actual = sendsInternsService.findByCompany(id);

        assertEquals(expected, actual);
        verify(sendsInternsRepository).findByCompany(id);
    }

    @Test
    void findBySchoolReturnsCollection() {
        String id = "1";
        Collection<SendsInternsResponse> expected = List.of(new SendsInternsResponse());
        when(sendsInternsRepository.findBySchool(id)).thenReturn(expected);

        Collection<SendsInternsResponse> actual = sendsInternsService.findBySchool(id);

        assertEquals(expected, actual);
        verify(sendsInternsRepository).findBySchool(id);
    }
}