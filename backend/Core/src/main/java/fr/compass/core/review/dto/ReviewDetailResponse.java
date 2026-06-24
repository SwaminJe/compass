package fr.compass.core.review.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReviewDetailResponse(
        UUID id,
        String title,
        String user_id,
        String displayName,
        String type,
        LocalDate dateStart,
        LocalDate dateEnd,
        Float ratingGlobal,
        String content,
        LocalDateTime createdAt,

        UUID schoolId,
        String schoolName,
        String program,
        Float ratingCourses,
        Float ratingJobMarket,
        Float ratingTeaching,
        Float ratingWorkload,
        Float ratingFaculty,

        UUID companyId,
        String companyName,
        String position,
        String internshipType,
        Integer durationWeeks,
        Integer searchDurationWeeks,
        Float ratingAtmosphere,
        Float ratingSupervision,
        Float ratingTasks,
        String salaryRange
) {}