package fr.compass.core.search.service;

import fr.compass.core.search.dto.PagedSearchResponseDTO;
import fr.compass.core.search.dto.RatingFilterDTO;
import fr.compass.core.search.dto.SearchRequestDTO;
import fr.compass.core.search.dto.SearchResponseDTO;
import fr.compass.core.search.entity.SearchEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles dynamic criteria building with multi-rating filtering.
 */
@ApplicationScoped
public class SearchService {

    @PersistenceContext
    EntityManager em;

    private final List<String> allowedRatingFields = Arrays.asList(
            "ratingAvg", "ratingCoursesAvg", "ratingJobMarketAvg", "ratingTeachingAvg",
            "ratingWorkloadAvg", "ratingFacultyAvg", "ratingAtmosphereAvg",
            "ratingSupervisionAvg", "ratingTasksAvg"
    );

    public PagedSearchResponseDTO search(SearchRequestDTO request, int page, int size) {

        CriteriaBuilder cb = em.getCriteriaBuilder();

        // Target SearchResponseDTO as the final query result type
        CriteriaQuery<SearchResponseDTO> cq = cb.createQuery(SearchResponseDTO.class);
        Root<SearchEntity> root = cq.from(SearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();

        if (request.name() != null && !request.name().isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("name")), "%" + request.name().toLowerCase() + "%"));
        }

        if (request.city() != null && !request.city().isBlank()) {
            predicates.add(cb.equal(cb.lower(root.get("city")), request.city().toLowerCase()));
        }

        if (request.tag() != null && !request.tag().isBlank()) {
            Expression<String> arrayToString = cb.function(
                    "array_to_string",
                    String.class,
                    root.get("tags"),
                    cb.literal(",")
            );
            predicates.add(cb.like(cb.lower(arrayToString), "%" + request.tag().toLowerCase() + "%"));
        }

        if (request.type() != null && !request.type().isBlank()) {
            predicates.add(cb.equal(root.get("type"), request.type().toUpperCase()));
        }

        // Loop through all provided rating filters to apply them simultaneously (AND condition)
        if (request.ratings() != null && !request.ratings().isEmpty()) {
            for (RatingFilterDTO filter : request.ratings()) {
                if (filter.field() != null && allowedRatingFields.contains(filter.field()) && filter.matchType() != null) {
                    Path<Float> ratingPath = root.get(filter.field());

                    switch (filter.matchType().toLowerCase()) {
                        case "exact":
                            if (filter.value() != null) {
                                predicates.add(cb.equal(ratingPath, filter.value()));
                            }
                            break;
                        case "sup":
                            if (filter.value() != null) {
                                predicates.add(cb.greaterThanOrEqualTo(ratingPath, filter.value()));
                            }
                            break;
                        case "inf":
                            if (filter.value() != null) {
                                predicates.add(cb.and(
                                        cb.lessThanOrEqualTo(ratingPath, filter.value()),
                                        cb.isNotNull(ratingPath)
                                ));
                            }
                            break;
                        case "range":
                            if (filter.value() != null && filter.max() != null) {
                                predicates.add(cb.between(ratingPath, filter.value(), filter.max()));
                            }
                            break;
                    }
                }
            }
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.desc(root.get("ratingAvg")));

        // Instantiates SearchResponseDTO directly from the SQL select clause (id, type)
        cq.select(cb.construct(SearchResponseDTO.class, root.get("id"), root.get("type")));

        List<SearchResponseDTO> items = em.createQuery(cq)
                .setFirstResult(page * size)
                .setMaxResults(size + 1)
                .getResultList();

        boolean hasNext = items.size() > size;
        if (hasNext) {
            items = new ArrayList<>(items);
            items.removeLast();
        }

        return new PagedSearchResponseDTO(items, hasNext);
    }
}