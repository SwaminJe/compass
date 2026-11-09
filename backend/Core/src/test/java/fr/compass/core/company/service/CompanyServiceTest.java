package fr.compass.core.company.service;

import fr.compass.core.company.dto.CompanyCardResponse;
import fr.compass.core.company.dto.CompanyDetailResponse;
import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.company.repository.CompanyRepository;
import fr.compass.core.forum.entity.ForumThreadEntity;
import fr.compass.core.forum.dto.ForumThreadSummary;
import fr.compass.core.forum.service.ForumThreadService;
import fr.compass.core.user.service.DisplayNameService;
import fr.compass.core.forum.repository.ForumThreadRepository;
import fr.compass.core.review.entity.InternshipReview;
import fr.compass.core.review.entity.ReviewEntity;
import fr.compass.core.review.repository.IntershipReviewRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CompanyServiceTest {

    @Mock CompanyRepository companyRepository;
    @Mock IntershipReviewRepository intershipReviewRepository;
    @Mock ForumThreadRepository forumThreadRepository;
    @Mock ForumThreadService forumThreadService;
    @Mock DisplayNameService displayNameService;

    @InjectMocks
    CompanyService companyService;

    private static final UUID COMPANY_ID = UUID.randomUUID();

    // ============================================================
    // Helpers
    // ============================================================

    private CompanyEntity makeCompany() {
        CompanyEntity company = new CompanyEntity();
        company.setId(COMPANY_ID);
        company.setName("Capgemini");
        company.setCity("Paris");
        company.setSector("Conseil & IT");
        company.setKeyPoints(new String[]{"Leader mondial", "Présence internationale"});
        company.setDescription("Groupe international de conseil et services numériques.");
        company.setRatingAvg(3.95f);
        company.setReviewCount(11);
        company.setRatingAtmosphereAvg(4.2f);
        company.setRatingSupervisionAvg(3.9f);
        company.setRatingTasksAvg(3.9f);
        return company;
    }

    private InternshipReview makeInternshipReview(ReviewEntity.ReviewStatus status, boolean anonymous) {
        ReviewEntity review = new ReviewEntity();
        review.setId(UUID.randomUUID());
        review.setUserId("uid_user_01");
        review.setStatus(status);
        review.setAnonymous(anonymous);
        review.setRatingGlobal(4.0f);
        review.setContent("Très bon stage chez Capgemini avec des missions variées et un encadrement de qualité.");

        InternshipReview ir = new InternshipReview();
        ir.setReview(review);
        ir.setPosition("Data Engineer");
        ir.setType(InternshipReview.InternshipType.stage);
        return ir;
    }

    private ForumThreadEntity makeThread() {
        ForumThreadEntity thread = new ForumThreadEntity();
        thread.setId(UUID.randomUUID());
        thread.setUserId("uid_user_01");
        thread.setTitle("Comment se passe le recrutement chez Capgemini ?");
        return thread;
    }

    // ============================================================
    // getCard
    // ============================================================

    @Test
    void getCard_shouldReturnCard() {
        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());

        CompanyCardResponse card = companyService.getCard(COMPANY_ID);

        assertNotNull(card);
        assertEquals("Capgemini", card.getName());
        assertEquals("Paris", card.getCity());
        assertEquals("Conseil & IT", card.getSector());
        assertEquals(3.95f, card.getRatingAvg());
        assertEquals(11, card.getReviewCount());
        assertNotNull(card.getKeyPoints());
        assertEquals(4.2f, card.getRatingAtmosphere());
        assertEquals(3.9f, card.getRatingSupervision());
        assertEquals(3.9f, card.getRatingTasks());
    }

    @Test
    void getCard_notFound_shouldThrow404() {
        when(companyRepository.findById(COMPANY_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> companyService.getCard(COMPANY_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    // ============================================================
    // getDetail
    // ============================================================

    @Test
    void getDetail_notFound_shouldThrow404() {
        when(companyRepository.findById(COMPANY_ID)).thenReturn(null);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> companyService.getDetail(COMPANY_ID));

        assertEquals(404, ex.getResponse().getStatus());
    }

    @Test
    void getDetail_shouldReturnRatings() {
        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());
        when(intershipReviewRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());
        when(forumThreadRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());

        CompanyDetailResponse detail = companyService.getDetail(COMPANY_ID);

        assertEquals(4.2f, detail.getRatingAtmosphere());
        assertEquals(3.9f, detail.getRatingSupervision());
        assertEquals(3.9f, detail.getRatingTasks());
    }

    @Test
    void getDetail_shouldOnlyReturnPublishedReviews() {
        InternshipReview published = makeInternshipReview(ReviewEntity.ReviewStatus.published, false);
        InternshipReview pending = makeInternshipReview(ReviewEntity.ReviewStatus.pending, false);
        InternshipReview rejected = makeInternshipReview(ReviewEntity.ReviewStatus.rejected, false);

        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());
        when(intershipReviewRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of(published, pending, rejected));
        when(forumThreadRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());

        CompanyDetailResponse detail = companyService.getDetail(COMPANY_ID);

        assertEquals(1, detail.getReviews().size());
    }

    @Test
    void getDetail_shouldIncludeAnonymousPublishedReviews() {
        InternshipReview anonymous = makeInternshipReview(ReviewEntity.ReviewStatus.published, true);

        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());
        when(intershipReviewRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of(anonymous));
        when(forumThreadRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());

        CompanyDetailResponse detail = companyService.getDetail(COMPANY_ID);

        assertEquals(1, detail.getReviews().size());
        assertNull(detail.getReviews().get(0).getUserId());
        assertEquals("Anonymous", detail.getReviews().get(0).getDisplayName());
    }

    @Test
    void getDetail_shouldReturnForum() {
        ForumThreadEntity thread = makeThread();

        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());
        when(intershipReviewRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());
        when(forumThreadRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of(thread));
        when(forumThreadService.summarize(List.of(thread))).thenReturn(List.of(ForumThreadSummary.builder()
                .id(thread.getId())
                .title(thread.getTitle())
                .messageCount(0)
                .anonymous(false)
                .build()));

        CompanyDetailResponse detail = companyService.getDetail(COMPANY_ID);

        assertEquals(1, detail.getForum().size());
        assertEquals("Comment se passe le recrutement chez Capgemini ?", detail.getForum().get(0).getTitle());
    }

    @Test
    void getDetail_emptyReviewsAndForum_shouldReturnEmptyLists() {
        when(companyRepository.findById(COMPANY_ID)).thenReturn(makeCompany());
        when(intershipReviewRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());
        when(forumThreadRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());

        CompanyDetailResponse detail = companyService.getDetail(COMPANY_ID);

        assertTrue(detail.getReviews().isEmpty());
        assertTrue(detail.getForum().isEmpty());
    }
}