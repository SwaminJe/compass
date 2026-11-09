package fr.compass.core.user.service;

import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.forum.entity.ForumMessageEntity;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.repository.ForumMessageRepository;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.ReviewRepository;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.user.dto.*;
import fr.compass.core.user.entity.UserCompanyEntity;
import fr.compass.core.user.entity.UserCompanyIdEntity;
import fr.compass.core.user.entity.UserSchoolEntity;
import fr.compass.core.user.entity.UserSchoolIdEntity;
import fr.compass.core.user.repository.UserCompanyRepository;
import fr.compass.core.user.repository.UserSchoolRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProfileServiceTest {

    @Mock
    ReviewRepository reviewRepository;
    @Mock
    ForumMessageRepository forumMessageRepository;
    @Mock
    UserCompanyRepository userCompanyRepository;
    @Mock
    UserSchoolRepository userSchoolRepository;

    @InjectMocks
    ProfileService profileService;

    private static final String UID = "uid_user_01";
    private static final String OTHER_UID = "uid_user_02";
    private static final UUID REVIEW_ID = UUID.randomUUID();
    private static final UUID MESSAGE_ID = UUID.randomUUID();

    // ============================================================
    // Helpers
    // ============================================================

    private UserSchoolEntity makeUserSchool() {
        SchoolEntity school = new SchoolEntity();
        school.setName("EPITA");

        UserSchoolIdEntity id = new UserSchoolIdEntity();
        id.setUserId(UID);
        id.setSchoolId(UUID.randomUUID());

        UserSchoolEntity us = new UserSchoolEntity();
        us.setId(id);
        us.setSchool(school);
        us.setDateStart(LocalDate.of(2021, 9, 1));
        us.setDateEnd(LocalDate.of(2024, 6, 30));
        return us;
    }

    private UserCompanyEntity makeUserCompany() {
        CompanyEntity company = new CompanyEntity();
        company.setName("Capgemini");

        UserCompanyIdEntity id = new UserCompanyIdEntity();
        id.setUserId(UID);
        id.setCompanyId(UUID.randomUUID());

        UserCompanyEntity uc = new UserCompanyEntity();
        uc.setId(id);
        uc.setCompany(company);
        uc.setDateStart(LocalDate.of(2023, 4, 1));
        uc.setDateEnd(LocalDate.of(2023, 9, 30));
        return uc;
    }

    private ReviewEntity makeSchoolReview(ReviewEntity.ReviewStatus status, boolean anonymous) {
        ReviewEntity review = new ReviewEntity();
        review.setId(REVIEW_ID);
        review.setUserId(UID);
        review.setType(ReviewEntity.ReviewType.school);
        review.setStatus(status);
        review.setAnonymous(anonymous);
        review.setRatingGlobal(4.0f);
        review.setContent("Très bonne école avec un excellent niveau en informatique et des projets très formateurs.");
        review.setDateStart(LocalDate.of(2021, 9, 1));
        review.setDateEnd(LocalDate.of(2024, 6, 30));
        review.setRejectionReason(status == ReviewEntity.ReviewStatus.rejected ? "Contenu inapproprié" : null);

        SchoolEntity school = new SchoolEntity();
        school.setName("EPITA");
        SchoolReview sr = new SchoolReview();
        sr.setReview(review);
        sr.setSchool(school);
        when(reviewRepository.getSchoolReview(REVIEW_ID)).thenReturn(sr);

        return review;
    }

    private ReviewEntity makeInternshipReview(ReviewEntity.ReviewStatus status, boolean anonymous) {
        ReviewEntity review = new ReviewEntity();
        review.setId(REVIEW_ID);
        review.setUserId(UID);
        review.setType(ReviewEntity.ReviewType.internship);
        review.setStatus(status);
        review.setAnonymous(anonymous);
        review.setRatingGlobal(4.0f);
        review.setContent("Très bon stage chez Capgemini avec des missions variées et un encadrement de qualité.");
        review.setDateStart(LocalDate.of(2023, 4, 1));
        review.setDateEnd(LocalDate.of(2023, 9, 30));
        review.setRejectionReason(status == ReviewEntity.ReviewStatus.rejected ? "Contenu inapproprié" : null);

        CompanyEntity company = new CompanyEntity();
        company.setName("Capgemini");
        InternshipReview ir = new InternshipReview();
        ir.setReview(review);
        ir.setCompany(company);
        when(reviewRepository.getInternshipReview(REVIEW_ID)).thenReturn(ir);

        return review;
    }

    private ForumMessageEntity makeMessage(ForumMessageEntity.MessageStatus status, boolean anonymous) {
        SchoolEntity school = new SchoolEntity();
        school.setName("EPITA");

        ForumThreadEntity thread = new ForumThreadEntity();
        thread.setTitle("Comment se passe la sélection pour la majeure IA ?");
        thread.setSchool(school);
        thread.setCompany(null);

        ForumMessageEntity message = new ForumMessageEntity();
        message.setId(MESSAGE_ID);
        message.setUserId(UID);
        message.setContent("Bonjour, je cherche des informations sur la sélection pour la majeure IA à EPITA.");
        message.setStatus(status);
        message.setAnonymous(anonymous);
        message.setThread(thread);
        message.setCreatedAt(LocalDateTime.now());
        return message;
    }

    // ============================================================
    // getProfile — owner
    // ============================================================

    @Test
    void getProfile_owner_emptyData_shouldReturnEmptyProfile() {
        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        assertNotNull(response);
        assertTrue(response.getSchools().isEmpty());
        assertTrue(response.getCompanies().isEmpty());
        assertTrue(response.getReviews().isEmpty());
        assertTrue(response.getMessages().isEmpty());
    }

    @Test
    void getProfile_firestoreUnavailable_shouldReturnNullProfilePicture() {
        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, false);

        assertNull(response.getProfilePicture());
    }

    @Test
    void getProfile_firestoreUnavailable_shouldReturnNullProfileFields() {
        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, false);

        assertNull(response.getDescription());
        assertNull(response.getBirthDate());
        assertNull(response.getGender());
        assertNull(response.getCurrentJobPosition());
    }

    @Test
    void getProfile_owner_shouldReturnAllReviewsIncludingAnonymousAndPending() {
        ReviewEntity published = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        ReviewEntity anonymous = makeSchoolReview(ReviewEntity.ReviewStatus.published, true);
        ReviewEntity pending = makeSchoolReview(ReviewEntity.ReviewStatus.pending, false);
        ReviewEntity rejected = makeSchoolReview(ReviewEntity.ReviewStatus.rejected, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(published, anonymous, pending, rejected));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        assertEquals(4, response.getReviews().size());
    }

    @Test
    void getProfile_owner_shouldReturnStatusAndRejectionReason() {
        ReviewEntity rejected = makeSchoolReview(ReviewEntity.ReviewStatus.rejected, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(rejected));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        ProfileReviewResponse review = response.getReviews().get(0);
        assertEquals(ReviewEntity.ReviewStatus.rejected, review.getStatus());
        assertEquals("Contenu inapproprié", review.getRejectionReason());
    }

    @Test
    void getProfile_owner_shouldReturnSchoolsAndCompanies() {
        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of(makeUserSchool()));
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of(makeUserCompany()));
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        assertEquals(1, response.getSchools().size());
        assertEquals("EPITA", response.getSchools().get(0).getSchoolName());
        assertEquals(1, response.getCompanies().size());
        assertEquals("Capgemini", response.getCompanies().get(0).getCompanyName());
    }

    @Test
    void getProfile_owner_shouldReturnAllMessagesIncludingHidden() {
        ForumMessageEntity visible = makeMessage(ForumMessageEntity.MessageStatus.visible, false);
        ForumMessageEntity hidden = makeMessage(ForumMessageEntity.MessageStatus.hidden, false);
        ForumMessageEntity pending = makeMessage(ForumMessageEntity.MessageStatus.pending, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of(visible, hidden, pending));

        ProfileResponse response = profileService.getProfile(UID, true);

        assertEquals(3, response.getMessages().size());
    }

    @Test
    void getProfile_owner_shouldReturnCorrectEntityNameForSchoolReview() {
        ReviewEntity review = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(review));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        assertEquals("EPITA", response.getReviews().get(0).getEntityName());
    }

    @Test
    void getProfile_owner_shouldReturnCorrectEntityNameForInternshipReview() {
        ReviewEntity review = makeInternshipReview(ReviewEntity.ReviewStatus.published, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(review));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, true);

        assertEquals("Capgemini", response.getReviews().get(0).getEntityName());
    }

    // ============================================================
    // getProfile — visiteur
    // ============================================================

    @Test
    void getProfile_visitor_shouldOnlyReturnPublishedNonAnonymousReviews() {
        ReviewEntity published = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        ReviewEntity anonymous = makeSchoolReview(ReviewEntity.ReviewStatus.published, true);
        ReviewEntity pending = makeSchoolReview(ReviewEntity.ReviewStatus.pending, false);
        ReviewEntity rejected = makeSchoolReview(ReviewEntity.ReviewStatus.rejected, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(published, anonymous, pending, rejected));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, false);

        assertEquals(1, response.getReviews().size());
        assertFalse(response.getReviews().get(0).getAnonymous());
    }

    @Test
    void getProfile_visitor_shouldNotReturnStatusOrRejectionReason() {
        ReviewEntity published = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of(published));
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, false);

        assertNull(response.getReviews().get(0).getStatus());
    }

    @Test
    void getProfile_visitor_shouldOnlyReturnVisibleNonAnonymousMessages() {
        ForumMessageEntity visible = makeMessage(ForumMessageEntity.MessageStatus.visible, false);
        ForumMessageEntity anonymous = makeMessage(ForumMessageEntity.MessageStatus.visible, true);
        ForumMessageEntity hidden = makeMessage(ForumMessageEntity.MessageStatus.hidden, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of(visible, anonymous, hidden));

        ProfileResponse response = profileService.getProfile(UID, false);

        assertEquals(1, response.getMessages().size());
        assertFalse(response.getMessages().get(0).getAnonymous());
    }

    @Test
    void getProfile_visitor_shouldNotReturnMessageStatus() {
        ForumMessageEntity visible = makeMessage(ForumMessageEntity.MessageStatus.visible, false);

        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of());
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of());
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of(visible));

        ProfileResponse response = profileService.getProfile(UID, false);

        assertNull(response.getMessages().get(0).getStatus());
    }

    @Test
    void getProfile_visitor_shouldStillReturnSchoolsAndCompanies() {
        when(userSchoolRepository.findByUserId(UID)).thenReturn(List.of(makeUserSchool()));
        when(userCompanyRepository.findByUserId(UID)).thenReturn(List.of(makeUserCompany()));
        when(reviewRepository.findByUserId(UID)).thenReturn(List.of());
        when(forumMessageRepository.findByUserId(UID)).thenReturn(List.of());

        ProfileResponse response = profileService.getProfile(UID, false);

        assertEquals(1, response.getSchools().size());
        assertEquals(1, response.getCompanies().size());
    }

    // ============================================================
    // toggleReviewAnonymous
    // ============================================================

    @Test
    void toggleReviewAnonymous_shouldInvertAnonymous() {
        ReviewEntity review = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(review);

        profileService.toggleReviewAnonymous(UID, REVIEW_ID);

        assertTrue(review.getAnonymous());
    }

    @Test
    void toggleReviewAnonymous_shouldInvertBackToFalse() {
        ReviewEntity review = makeSchoolReview(ReviewEntity.ReviewStatus.published, true);
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(review);

        profileService.toggleReviewAnonymous(UID, REVIEW_ID);

        assertFalse(review.getAnonymous());
    }

    @Test
    void toggleReviewAnonymous_reviewNotFound_shouldThrow404() {
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.toggleReviewAnonymous(UID, REVIEW_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void toggleReviewAnonymous_wrongOwner_shouldThrow403() {
        ReviewEntity review = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(review);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.toggleReviewAnonymous(OTHER_UID, REVIEW_ID));

        assertEquals(403, ex.getResponse().getStatus());
    }

    // ============================================================
    // deleteReview
    // ============================================================

    @Test
    void deleteReview_reviewNotFound_shouldThrow404() {
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.deleteReview(UID, REVIEW_ID, "Bearer token"));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void deleteReview_wrongOwner_shouldThrow403() {
        ReviewEntity review = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        when(reviewRepository.findById(REVIEW_ID)).thenReturn(review);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.deleteReview(OTHER_UID, REVIEW_ID, "Bearer token"));

        assertEquals(403, ex.getResponse().getStatus());
    }

    // ============================================================
    // toggleMessageAnonymous
    // ============================================================

    @Test
    void toggleMessageAnonymous_shouldInvertAnonymous() {
        ForumMessageEntity message = makeMessage(ForumMessageEntity.MessageStatus.visible, false);
        when(forumMessageRepository.findById(MESSAGE_ID)).thenReturn(message);

        profileService.toggleMessageAnonymous(UID, MESSAGE_ID);

        assertTrue(message.getAnonymous());
    }

    @Test
    void toggleMessageAnonymous_messageNotFound_shouldThrow404() {
        when(forumMessageRepository.findById(MESSAGE_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.toggleMessageAnonymous(UID, MESSAGE_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void toggleMessageAnonymous_wrongOwner_shouldThrow403() {
        ForumMessageEntity message = makeMessage(ForumMessageEntity.MessageStatus.visible, false);
        when(forumMessageRepository.findById(MESSAGE_ID)).thenReturn(message);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.toggleMessageAnonymous(OTHER_UID, MESSAGE_ID));

        assertEquals(403, ex.getResponse().getStatus());
    }

    // ============================================================
    // deleteMessage
    // ============================================================

    @Test
    void deleteMessage_messageNotFound_shouldThrow404() {
        when(forumMessageRepository.findById(MESSAGE_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.deleteMessage(UID, MESSAGE_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void deleteMessage_wrongOwner_shouldThrow403() {
        ForumMessageEntity message = makeMessage(ForumMessageEntity.MessageStatus.visible, false);
        when(forumMessageRepository.findById(MESSAGE_ID)).thenReturn(message);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> profileService.deleteMessage(OTHER_UID, MESSAGE_ID));

        assertEquals(403, ex.getResponse().getStatus());
    }
}