package fr.compass.graph.service;

import fr.compass.graph.dto.SearchResponse;
import fr.compass.graph.entity.SearchType;
import fr.compass.graph.repository.SearchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private SearchRepository searchRepository;

    @InjectMocks
    private SearchService searchService;

    @Test
    void searchReturnsList() {
        String name = "compass";
        SearchType type = SearchType.COMPANY;
        List<SearchResponse> expected = List.of(new SearchResponse());

        when(searchRepository.search(name, type)).thenReturn(expected);

        List<SearchResponse> actual = searchService.search(name, type);

        assertEquals(expected, actual);
        verify(searchRepository).search(name, type);
    }

    @Test
    void searchNoResultsReturnsEmpty() {
        String name = "unknown";
        SearchType type = SearchType.SCHOOL;

        when(searchRepository.search(name, type)).thenReturn(Collections.emptyList());

        List<SearchResponse> actual = searchService.search(name, type);

        assertTrue(actual.isEmpty());
        verify(searchRepository).search(name, type);
    }

    @Test
    void searchEmptyNameReturnsList() {
        String name = "";
        SearchType type = SearchType.COMPANY;
        List<SearchResponse> expected = List.of(new SearchResponse());

        when(searchRepository.search(name, type)).thenReturn(expected);

        List<SearchResponse> actual = searchService.search(name, type);

        assertEquals(expected, actual);
        verify(searchRepository).search(name, type);
    }

    @Test
    void searchNullTypeReturnsList() {
        String name = "compass";
        List<SearchResponse> expected = List.of(new SearchResponse());

        when(searchRepository.search(name, null)).thenReturn(expected);

        List<SearchResponse> actual = searchService.search(name, null);

        assertEquals(expected, actual);
        verify(searchRepository).search(name, null);
    }
}