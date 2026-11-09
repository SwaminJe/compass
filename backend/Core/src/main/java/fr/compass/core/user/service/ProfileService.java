package fr.compass.core.user.service;

import fr.compass.core.forum.entity.ForumMessageEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.IntershipReviewRepository;
import fr.compass.core.review.repository.ReviewRepository;
import fr.compass.core.review.repository.SchoolReviewRepository;
import fr.compass.core.review.service.ReviewService;
import fr.compass.core.user.dto.*;
import fr.compass.core.user.entity.UserCompanyEntity;
import fr.compass.core.user.entity.UserSchoolEntity;
import fr.compass.core.user.repository.UserCompanyRepository;
import fr.compass.core.user.repository.UserSchoolRepository;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserRecord;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ProfileService {
    @Inject
    ReviewRepository reviewRepository;

    @Inject
    ForumMessageRepository forumMessageRepository;

    @Inject
    UserCompanyRepository userCompanyRepository;

    @Inject
    UserSchoolRepository userSchoolRepository;

    @Inject
    SchoolReviewRepository schoolReviewRepository;

    @Inject
    IntershipReviewRepository intershipReviewRepository;

    @Inject
    ReviewService reviewService;

   @Transactional
    public ProfileResponse getProfile(String uid, boolean isOwner) {

       String displayName = null;
       try {
           UserRecord userRecord = FirebaseAuth.getInstance().getUser(uid);
           displayName = userRecord.getDisplayName();
       } catch (Exception e) {
       }

       // The profile picture and profile fields are stored in the Firestore users document, written by the Authentication service
       String profilePicture = null;
       String description = null;
       String birthDate = null;
       String gender = null;
       String currentJobPosition = null;
       try {
           DocumentSnapshot userDocument = FirestoreClient.getFirestore().collection("users").document(uid).get().get();
           if (userDocument.exists()) {
               profilePicture = userDocument.getString("profilePicture");
               description = userDocument.getString("description");
               birthDate = userDocument.getString("birthDate");
               gender = userDocument.getString("gender");
               currentJobPosition = userDocument.getString("currentJobPosition");
           }
       } catch (Exception e) {
       }

        List<UserSchoolEntity> userSchools = userSchoolRepository.findByUserId(uid);
        List<UserSchoolResponse> schools = userSchools.stream()
                .map(school -> UserSchoolResponse.builder()
                        .schoolId(school.getId().getSchoolId())
                        .schoolName(school.getSchool().getName())
                        .description(school.getSchool().getDescription())
                        .domains(school.getSchool().getDomains())
                        .dateStart(school.getDateStart())
                        .dateEnd(school.getDateEnd())
                        .build()).toList();

        List<UserCompanyEntity> userCompanies = userCompanyRepository.findByUserId(uid);
        List<UserCompanyResponse> companies = userCompanies.stream()
                .map(company -> UserCompanyResponse.builder()
                        .companyId(company.getId().getCompanyId())
                        .companyName(company.getCompany().getName())
                        .description(company.getCompany().getDescription())
                        .sector(company.getCompany().getSector())
                        .dateStart(company.getDateStart())
                        .dateEnd(company.getDateEnd())
                        .build()).toList();

        List<ReviewEntity>  userReviews = reviewRepository.findByUserId(uid);
        List<ProfileReviewResponse> reviews = userReviews.stream()
                .filter(review -> isOwner ||
                        (review.getStatus() == ReviewEntity.ReviewStatus.published && !review.getAnonymous()))
                .map(review -> ProfileReviewResponse.builder()
                        .id(review.getId())
                        .type(review.getType())
                        .dateStart(review.getDateStart())
                        .dateEnd(review.getDateEnd())
                        .ratingGlobal(review.getRatingGlobal())
                        .content(review.getContent())
                        .anonymous(review.getAnonymous())
                        .status(isOwner ? review.getStatus() : null)
                        .rejectionReason(review.getRejectionReason())
                        .entityName(review.getType() == ReviewEntity.ReviewType.school ? reviewRepository.getSchoolReview(review.getId()).getSchool().getName() : reviewRepository.getInternshipReview(review.getId()).getCompany().getName())
                        .build()).toList();

        List<ForumMessageEntity> userMessages = forumMessageRepository.findByUserId(uid);
        List<ProfileMessageResponse> messages = userMessages.stream()
                .filter(review -> isOwner ||
                        (review.getStatus() == ForumMessageEntity.MessageStatus.visible && !review.getAnonymous()))
                .map(message -> ProfileMessageResponse.builder()
                        .id(message.getId())
                        .content(message.getContent())
                        .threadTitle(message.getThread().getTitle())
                        .status(isOwner ? message.getStatus() : null)
                        .anonymous(message.getAnonymous())
                        .createdAt(message.getCreatedAt())
                        .entityName(message.getThread().getSchool() == null ? message.getThread().getCompany().getName() : message.getThread().getSchool().getName())
                        .build()).toList();

        return ProfileResponse.builder().uid(uid).displayName(displayName).profilePicture(profilePicture)
                .description(description).birthDate(birthDate).gender(gender).currentJobPosition(currentJobPosition)
                .schools(schools).companies(companies).reviews(reviews).messages(messages).build();
    }

    @Transactional
    public void toggleReviewAnonymous(String uid, UUID reviewId) {
        ReviewEntity review = reviewRepository.findById(reviewId);
        if (review == null) {
            throw new WebApplicationException("Review not found", 404);
        }
        if (!review.getUserId().equals(uid)) {
            throw new WebApplicationException("Forbidden", 403);
        }
        review.setAnonymous(!review.getAnonymous());
    }

    @Transactional
    public void deleteReview(String uid, UUID reviewId, String authHeader) {
       ReviewEntity review = reviewRepository.findById(reviewId);
       if (review == null) {
           throw new WebApplicationException("Review not found", 404);
       }
       if (!review.getUserId().equals(uid)) {
           throw  new WebApplicationException("Forbidden",403);
       }
        SchoolReview sr = schoolReviewRepository.find("review.id", reviewId).firstResult();
        UUID schoolId = sr != null ? sr.getSchool().getId() : null;
        if (sr != null) sr.delete();
        InternshipReview ir = intershipReviewRepository.find("review.id", reviewId).firstResult();
        UUID companyId = ir != null ? ir.getCompany().getId() : null;
        if (ir != null) ir.delete();
        boolean wasPublished = review.getStatus() == ReviewEntity.ReviewStatus.published;
        review.delete();

        // Only published reviews count in the averages: keep them (and the graph) in sync.
        if (wasPublished) {
            if (schoolId != null) reviewService.recalculateSchoolStats(schoolId, authHeader);
            if (companyId != null) reviewService.recalculateCompanyStats(companyId, authHeader);
        }
    }

    @Transactional
    public void toggleMessageAnonymous(String uid, UUID messageId) {
       ForumMessageEntity message = forumMessageRepository.findById(messageId);
       if (message == null) {
           throw new WebApplicationException("Message not found", 404);
       }
       if (!message.getUserId().equals(uid)) {
           throw new WebApplicationException("Forbidden", 403);
       }
       message.setAnonymous(!message.getAnonymous());
    }

    @Transactional
    public void deleteMessage(String uid, UUID messageId) {
       ForumMessageEntity message = forumMessageRepository.findById(messageId);
       if (message == null) {
           throw new WebApplicationException("Review not found", 404);
       }
       if (!message.getUserId().equals(uid)) {
           throw new WebApplicationException("Forbidden", 403);
       }
       message.delete();
    }
}
