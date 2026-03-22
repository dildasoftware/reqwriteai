package com.reqwriteai.repository;

import com.reqwriteai.entity.Requirement;
import com.reqwriteai.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, UUID> {

    @Query("SELECT s FROM UserStory s LEFT JOIN FETCH s.acceptanceCriteria " +
            "WHERE s.requirement = :req " +
            "ORDER BY s.priority ASC")
    List<UserStory> findByRequirementOrderByPriorityAsc(@Param("req") Requirement req);

    List<UserStory> findByRequirement_Project_IdOrderByCreatedAtDesc(UUID projectId);

    List<UserStory> findByRequirement_Project_Id(UUID projectId);

    long countByRequirement_Id(UUID requirementId);
}
