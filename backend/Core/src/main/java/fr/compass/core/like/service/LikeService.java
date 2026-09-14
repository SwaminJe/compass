package fr.compass.core.like.service;

import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.like.dto.CreateLikeDto;
import fr.compass.core.like.dto.LikeResponseDto;
import fr.compass.core.like.entity.LikeEntity;
import fr.compass.core.like.repository.LikeRepository;
import fr.compass.core.school.entity.SchoolEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class LikeService {

    @Inject
    LikeRepository likeRepository;

    @Transactional
    public LikeResponseDto createLike(String userId, CreateLikeDto dto) {
        if (dto == null || (dto.schoolId == null && dto.companyId == null)) {
            throw new WebApplicationException("Either schoolId or companyId must be provided", 400);
        }

        if (dto.schoolId != null && dto.companyId != null) {
            throw new WebApplicationException("Cannot like both a school and a company simultaneously", 400);
        }

        LikeEntity like = new LikeEntity();
        like.setUserId(userId);

        if (dto.schoolId != null) {
            if (likeRepository.findByUserAndSchool(userId, dto.schoolId).isPresent()) {
                throw new WebApplicationException("School already liked", 409);
            }
            SchoolEntity school = new SchoolEntity();
            school.setId(dto.schoolId);
            like.setSchool(school);
        } else {
            if (likeRepository.findByUserAndCompany(userId, dto.companyId).isPresent()) {
                throw new WebApplicationException("Company already liked", 409);
            }
            CompanyEntity company = new CompanyEntity();
            company.setId(dto.companyId);
            like.setCompany(company);
        }

        likeRepository.persist(like);
        return LikeResponseDto.fromEntity(like);
    }

    public List<LikeResponseDto> getLikesByUser(String userId) {
        return likeRepository.findByUserId(userId).stream()
                .map(LikeResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteSchoolLike(String userId, UUID schoolId) {
        var likeOpt = likeRepository.findByUserAndSchool(userId, schoolId);
        if (likeOpt.isEmpty()) {
            throw new WebApplicationException("Like not found", 404);
        }
        likeRepository.delete(likeOpt.get());
    }

    @Transactional
    public void deleteCompanyLike(String userId, UUID companyId) {
        var likeOpt = likeRepository.findByUserAndCompany(userId, companyId);
        if (likeOpt.isEmpty()) {
            throw new WebApplicationException("Like not found", 404);
        }
        likeRepository.delete(likeOpt.get());
    }
}