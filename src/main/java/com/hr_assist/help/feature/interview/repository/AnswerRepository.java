package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.AnswerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnswerRepository extends JpaRepository<AnswerEntity, Long> {
    List<AnswerEntity> findByInterviewId(Long interviewId);

    @Query("SELECT a FROM AnswerEntity a WHERE a.interview.candidate.id = :candidateId")
    List<AnswerEntity> findByCandidateId(@Param("candidateId") Long candidateId);
}
