package com.app.project_service.repository;

import com.app.project_service.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    
    List<ProjectMember> findByProjectId(Long projectId);
    
    List<ProjectMember> findByMemberId(Long memberId);
    
    ProjectMember findByProjectIdAndMemberId(Long projectId, Long memberId);
    
    @Query("SELECT pm.memberId FROM ProjectMember pm WHERE pm.projectId = :projectId")
    List<Long> findMemberIdsByProjectId(@Param("projectId") Long projectId);
    
    @Query("SELECT pm.projectId FROM ProjectMember pm WHERE pm.memberId = :memberId")
    List<Long> findProjectIdsByMemberId(@Param("memberId") Long memberId);
    
    void deleteByProjectIdAndMemberId(Long projectId, Long memberId);
    
    @Modifying
    @Query("DELETE FROM ProjectMember pm WHERE pm.projectId = :projectId")
    void deleteByProjectId(@Param("projectId") Long projectId);
}