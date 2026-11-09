package fr.compass.core.school.service;

import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.service.ForumThreadService;
import fr.compass.core.user.service.DisplayNameService;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.entity.SchoolReview;
import fr.compass.core.review.repository.SchoolReviewRepository;
import fr.compass.core.school.dto.SchoolCardResponse;
import fr.compass.core.school.dto.SchoolDetailReponse;
import fr.compass.core.school.entity.SchoolEntity;
import fr.compass.core.school.repository.SchoolRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SchoolServiceTest {

    @Mock SchoolRepository schoolRepository;
    @Mock SchoolReviewRepository schoolReviewRepository;
    @Mock ForumThreadRepository forumThreadRepository;
    @Mock ForumThreadService forumThreadService;
    @Mock DisplayNameService displayNameService;

    @InjectMocks
    SchoolService schoolService;

    private static final UUID SCHOOL_ID = UUID.randomUUID();

    // ============================================================
    // Helpers
    // ============================================================

    private SchoolEntity makeSchool() {
        SchoolEntity school = new SchoolEntity();
        school.setId(SCHOOL_ID);
        school.setName("EPITA");
        school.setCity("Paris");
        school.setDomains(new String[]{"Informatique", "IA"});
        school.setKeyPoints(new String[]{"Pédagogie par projets", "Fort réseau"});
        school.setDescription("École d'ingénieurs spécialisée en informatique.");
        school.setRatingAvg(4.0f);
        school.setReviewCount(3);
        school.setRatingCoursesAvg(4.0f);
        school.setRatingJobMarketAvg(4.5f);
        school.setRatingTeachingAvg(3.8f);
        school.setRatingWorkloadAvg(2.7f);
        school.setRatingFacultyAvg(4.0f);
        return school;
    }

    private SchoolReview makeSchoolReview(ReviewEntity.ReviewStatus status, boolean anonymous) {
        ReviewEntity review = new ReviewEntity();
        review.setId(UUID.randomUUID());
        review.setUserId("uid_user_01");
        review.setStatus(status);
        review.setAnonymous(anonymous);
        review.setRatingGlobal(4.0f);
        review.setContent("Très bonne école avec un excellent niveau en informatique et des projets très formateurs.");

        SchoolReview sr = new SchoolReview();
        sr.setReview(review);
        sr.setProgram("Ingénierie Informatique");
        return sr;
    }

    private ForumThreadEntity makeThread() {
        ForumThreadEntity thread = new ForumThreadEntity();
        thread.setId(UUID.randomUUID());
        thread.setUserId("uid_user_01");
        thread.setTitle("Comment se passe la sélection pour la majeure IA ?");
        return thread;
    }

    // ============================================================
    // getCard
    // ============================================================

    @Test
    void getCard_shouldReturnCard() {
        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());

        SchoolCardResponse card = schoolService.getCard(SCHOOL_ID);

        assertNotNull(card);
        assertEquals("EPITA", card.getName());
        assertEquals("Paris", card.getCity());
        assertEquals(4.0f, card.getRatingAvg());
        assertEquals(3, card.getReviewCount());
        assertNotNull(card.getDomains());
        assertNotNull(card.getKeyPoints());
        assertEquals(4.0f, card.getRatingCourses());
        assertEquals(4.5f, card.getRatingJobMarket());
        assertEquals(3.8f, card.getRatingTeaching());
        assertEquals(2.7f, card.getRatingWorkload());
        assertEquals(4.0f, card.getRatingFaculty());
    }

    @Test
    void getCard_notFound_shouldThrow404() {
        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> schoolService.getCard(SCHOOL_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    // ============================================================
    // getDetail
    // ============================================================

    @Test
    void getDetail_notFound_shouldThrow404() {
        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> schoolService.getDetail(SCHOOL_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void getDetail_shouldReturnRatings() {
        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals(4.0f, detail.getRatingCourses());
        assertEquals(4.5f, detail.getRatingJobMarket());
        assertEquals(3.8f, detail.getRatingTeaching());
        assertEquals(2.7f, detail.getRatingWorkload());
        assertEquals(4.0f, detail.getRatingFaculty());
    }

    @Test
    void getDetail_shouldOnlyReturnPublishedReviews() {
        SchoolReview published = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        SchoolReview pending = makeSchoolReview(ReviewEntity.ReviewStatus.pending, false);
        SchoolReview rejected = makeSchoolReview(ReviewEntity.ReviewStatus.rejected, false);

        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of(published, pending, rejected));
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals(1, detail.getReviews().size());
    }

    @Test
    void getDetail_shouldIncludeAnonymousPublishedReviews() {
        SchoolReview anonymous = makeSchoolReview(ReviewEntity.ReviewStatus.published, true);

        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of(anonymous));
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals(1, detail.getReviews().size());
        assertNull(detail.getReviews().get(0).getUserId());
        assertEquals("Anonymous", detail.getReviews().get(0).getDisplayName());
    }

    @Test
    void getDetail_shouldResolveAuthorNamesInOneBatch() {
        SchoolReview first = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);
        SchoolReview second = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);

        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of(first, second));
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());
        when(displayNameService.resolve(anyCollection())).thenReturn(Map.of("uid_user_01", "Alice Martin"));

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals("Alice Martin", detail.getReviews().get(0).getDisplayName());
        assertEquals("Alice Martin", detail.getReviews().get(1).getDisplayName());
        verify(displayNameService, times(1)).resolve(anyCollection());
    }

    @Test
    void getDetail_unknownAuthor_shouldShowAnonymous() {
        SchoolReview review = makeSchoolReview(ReviewEntity.ReviewStatus.published, false);

        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of(review));
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());
        when(displayNameService.resolve(anyCollection())).thenReturn(Map.of());

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals("Anonymous", detail.getReviews().get(0).getDisplayName());
    }

    @Test
    void getDetail_shouldReturnForum() {
        ForumThreadEntity thread = makeThread();

        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of(thread));
        when(forumThreadService.summarize(List.of(thread))).thenReturn(List.of(ForumThreadSummary.builder()
                .id(thread.getId())
                .title(thread.getTitle())
                .messageCount(0)
                .anonymous(false)
                .build()));

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertEquals(1, detail.getForum().size());
        assertEquals("Comment se passe la sélection pour la majeure IA ?", detail.getForum().get(0).getTitle());
    }

    @Test
    void getDetail_emptyReviewsAndForum_shouldReturnEmptyLists() {
        when(schoolRepository.findById(SCHOOL_ID)).thenReturn(makeSchool());
        when(schoolReviewRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());
        when(forumThreadRepository.findBySchoolId(SCHOOL_ID)).thenReturn(List.of());

        SchoolDetailReponse detail = schoolService.getDetail(SCHOOL_ID);

        assertTrue(detail.getReviews().isEmpty());
        assertTrue(detail.getForum().isEmpty());
    }
}