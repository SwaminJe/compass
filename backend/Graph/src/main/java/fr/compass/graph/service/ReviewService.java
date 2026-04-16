package fr.compass.graph.service;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.cloud.FirestoreClient;
import fr.compass.graph.dto.ReviewRequest;
import fr.compass.graph.dto.ReviewResponse;
import fr.compass.graph.entity.Review;
import fr.compass.graph.repository.ReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import java.util.Collection;
import java.util.stream.Collectors;

@ApplicationScoped
public class ReviewService {

    @Inject
    ReviewRepository reviewRepository;

    public void create(String authHeader, ReviewRequest request) {
        try {
            String token = authHeader.substring(7);
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
            String uid = decoded.getUid();
            String name = decoded.getName();

            Firestore db = FirestoreClient.getFirestore();
            var doc = db.collection("users").document(uid).get().get();
            String schoolName = doc.exists() ? doc.getString("schoolName") : null;

            reviewRepository.create(uid, name, schoolName, request);

        } catch (WebApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new WebApplicationException("Invalid token", 401);
        }
    }

    public Collection<ReviewResponse> findByCompany(Long companyId) {
        return reviewRepository.findByCompany(companyId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Collection<ReviewResponse> findBySchool(Long schoolId) {
        return reviewRepository.findBySchool(schoolId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public double getAverageRating(Long companyId) {
        return reviewRepository.getAverageRating(companyId);
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .studentUid(review.getStudent().getUid())
                .companyId(review.getCompany().getId())
                .companyName(review.getCompany().getName())
                .schoolId(review.getStudent().getSchool() != null ? review.getStudent().getSchool().getId() : null)
                .schoolName(review.getStudent().getSchool() != null ? review.getStudent().getSchool().getName() : null)
                .rating(review.getRating())
                .comment(review.getComment())
                .year(review.getYear())
                .build();
    }
}