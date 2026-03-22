package com.reqwriteai.repository;

import com.reqwriteai.entity.Project;
import com.reqwriteai.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequirementRepository extends JpaRepository<Requirement, UUID> {
    List<Requirement> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<Requirement> findByProjectId(UUID projectId);

    List<Requirement> findByProjectOrderByCreatedAtDesc(Project project);

    long countByProject_Id(UUID projectId);
}
