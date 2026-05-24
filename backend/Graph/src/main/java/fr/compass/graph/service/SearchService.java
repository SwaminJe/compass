package fr.compass.graph.service;

import fr.compass.graph.dto.SearchResponse;
import fr.compass.graph.entity.SearchType;
import fr.compass.graph.repository.SearchRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class SearchService {

    @Inject
    SearchRepository searchRepository;

    public List<SearchResponse> search(String name, SearchType type) {
        return searchRepository.search(name, type);
    }
}