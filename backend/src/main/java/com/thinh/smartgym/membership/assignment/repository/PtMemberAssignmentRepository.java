package com.thinh.smartgym.membership.assignment.repository;

import com.thinh.smartgym.membership.assignment.entity.PtMemberAssignment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PtMemberAssignmentRepository extends JpaRepository<PtMemberAssignment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT assignment FROM PtMemberAssignment assignment
            WHERE assignment.pt.id = :ptId AND assignment.member.id = :memberId
            """)
    Optional<PtMemberAssignment> findPairForUpdate(@Param("ptId") Long ptId,
                                                    @Param("memberId") Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT assignment FROM PtMemberAssignment assignment WHERE assignment.id = :id")
    Optional<PtMemberAssignment> findByIdForUpdate(@Param("id") Long id);

    boolean existsByPtIdAndMemberIdAndActiveTrue(Long ptId, Long memberId);

    @EntityGraph(attributePaths = {"pt", "member"})
    List<PtMemberAssignment> findAllByMemberIdAndActiveTrue(Long memberId);

    @EntityGraph(attributePaths = {"pt", "member"})
    List<PtMemberAssignment> findAllByOrderByCreatedAtDesc();
}
