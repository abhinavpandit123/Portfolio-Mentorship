package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.MentorProfile;
import com.portfolio.mentorship_platform.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MentorProfileRepository extends JpaRepository<MentorProfile, Long> {

    Optional<MentorProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<MentorProfile> findByUserRole(Role role);

    @Query("""
            select m from MentorProfile m
            where m.user.role = :role
              and (:expertise is null or lower(coalesce(m.expertise, ''))
                   like lower(concat('%', :expertise, '%')))
              and (:minExperience is null or m.yearsOfExperience >= :minExperience)
              and (:maxExperience is null or m.yearsOfExperience <= :maxExperience)
            """)
    List<MentorProfile> filterMentors(
            @Param("role") Role role,
            @Param("expertise") String expertise,
            @Param("minExperience") Integer minExperience,
            @Param("maxExperience") Integer maxExperience);

    @Query("""
            select m from MentorProfile m
            where m.user.role = :role
              and (
                lower(coalesce(m.expertise, '')) like lower(concat('%', :search, '%'))
                or lower(coalesce(m.specialization, '')) like lower(concat('%', :search, '%'))
                or lower(coalesce(m.qualifications, '')) like lower(concat('%', :search, '%'))
                or lower(coalesce(m.achievements, '')) like lower(concat('%', :search, '%'))
                or lower(m.user.name) like lower(concat('%', :search, '%'))
              )
            """)
    List<MentorProfile> searchMentors(@Param("role") Role role, @Param("search") String search);
}
