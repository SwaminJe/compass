package fr.compass.graph.service;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.repository.CompanyGraphRepository;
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
class CompanyServiceTest {

    @Mock
    private CompanyGraphRepository companyRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void createReturnsCompany() {
        String header = "Bearer token";
        CompanyRequest request = new CompanyRequest();
        CompanyResponse expected = new CompanyResponse();

        when(authService.verifyToken(header)).thenReturn("uid123");
        when(companyRepository.create(request)).thenReturn(expected);

        CompanyResponse actual = companyService.create(header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(companyRepository).create(request);
    }

    @Test
    void createThrowsWhenAuthFails() {
        String header = "Bearer invalid";
        CompanyRequest request = new CompanyRequest();

        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> companyService.create(header, request));
        verifyNoInteractions(companyRepository);
    }

    @Test
    void findAllReturnsCollection() {
        Collection<CompanyResponse> expected = List.of(new CompanyResponse());
        when(companyRepository.findAll()).thenReturn(expected);

        Collection<CompanyResponse> actual = companyService.findAll();

        assertEquals(expected, actual);
        verify(companyRepository).findAll();
    }

    @Test
    void findByIdReturnsCompany() {
        String id = "1";
        CompanyResponse expected = new CompanyResponse();
        when(companyRepository.findById(id)).thenReturn(expected);

        CompanyResponse actual = companyService.findById(id);

        assertEquals(expected, actual);
        verify(companyRepository).findById(id);
    }

    @Test
    void updateStatsReturnsCompany() {
        String id = "1";
        String header = "Bearer token";
        CompanyRequest request = mock(CompanyRequest.class);
        CompanyResponse expected = new CompanyResponse();

        when(request.getRatingAvg()).thenReturn(4.5F);
        when(request.getReviewCount()).thenReturn(10);
        when(authService.verifyToken(header)).thenReturn("uid123");
        when(companyRepository.updateStats(id, 4.5F, 10)).thenReturn(expected);

        CompanyResponse actual = companyService.updateStats(id, header, request);

        assertEquals(expected, actual);
        verify(authService).verifyToken(header);
        verify(companyRepository).updateStats(id, 4.5F, 10);
    }

    @Test
    void updateStatsThrowsWhenAuthFails() {
        String id = "1";
        String header = "Bearer invalid";
        CompanyRequest request = new CompanyRequest();

        when(authService.verifyToken(header)).thenThrow(new WebApplicationException(401));

        assertThrows(WebApplicationException.class, () -> companyService.updateStats(id, header, request));
        verifyNoInteractions(companyRepository);
    }
}