package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.dto.*;
import com.hr_assist.help.feature.interview.entity.*;
import com.hr_assist.help.feature.interview.repository.*;
import com.hr_assist.help.feature.user.entity.UserEntity;
import com.hr_assist.help.feature.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplTest {

    @Mock private InterviewRepository interviewRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private AnswerRepository answerRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryService categoryService;

    @InjectMocks
    private InterviewServiceImpl interviewService;

    private UserEntity candidate;
    private CategoryEntity coreCategory;
    private QuestionEntity question;

    @BeforeEach
    void setUp() {
        candidate = new UserEntity();
        candidate.setId(1L);
        candidate.setEmail("candidate@test.com");
        candidate.setFullName("Candidate");
        candidate.setRole(UserEntity.Role.CANDIDATE);

        coreCategory = new CategoryEntity();
        coreCategory.setId(10L);
        coreCategory.setPath("/Java/Core");

        // переводы категории
        CategoryTranslationEntity ct = new CategoryTranslationEntity();
        ct.setLanguageCode("en");
        ct.setName("Core");
        ct.setCategory(coreCategory);
        coreCategory.setTranslations(new HashSet<>(List.of(ct)));

        // вопрос с переводом
        question = new QuestionEntity();
        question.setId(100L);
        question.setCategory(coreCategory);
        question.setDifficulty(3);

        QuestionTranslationEntity qt = new QuestionTranslationEntity();
        qt.setLanguageCode("en");
        qt.setText("What is ArrayList?");
        qt.setExpectedAnswer("Dynamic array");
        qt.setQuestion(question);
        question.setTranslations(new HashSet<>(List.of(qt)));
    }

    // ================== startInterview ==================

    @Test
    void startInterview_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(candidate));
        when(categoryService.getCategoryByPath("/Java/Core")).thenReturn(coreCategory);

        // 1) возвращаем список случайных ID
        when(questionRepository.findRandomIdsByCategoryPath("/Java/Core", 1))
                .thenReturn(List.of(100L));

        // 2) возвращаем сущности с переводами по этим ID
        when(questionRepository.findByIdsWithTranslations(List.of(100L)))
                .thenReturn(List.of(question));

        InterviewEntity saved = new InterviewEntity();
        saved.setId(50L);
        when(interviewRepository.save(any(InterviewEntity.class))).thenReturn(saved);

        InterviewSessionDto result = interviewService.startInterview(1L, "/Java/Core", 1, "en");

        assertThat(result).isNotNull();
        assertThat(result.getInterviewId()).isEqualTo(50L);
        assertThat(result.getCategory()).isEqualTo("Core");
        assertThat(result.getQuestions()).hasSize(1);
        assertThat(result.getQuestions().get(0).getText()).isEqualTo("What is ArrayList?");

        verify(interviewRepository).save(any(InterviewEntity.class));
    }

    @Test
    void startInterview_candidateNotFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.startInterview(99L, "/Java/Core", 1, "en"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Candidate not found");
    }

    @Test
    void startInterview_notEnoughQuestions_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(candidate));
        when(categoryService.getCategoryByPath("/Java/Core")).thenReturn(coreCategory);

        // просим 5 вопросов, БД вернула только 1 ID
        when(questionRepository.findRandomIdsByCategoryPath("/Java/Core", 5))
                .thenReturn(List.of(100L));

        assertThatThrownBy(() -> interviewService.startInterview(1L, "/Java/Core", 5, "en"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not enough questions");
    }


    // ================== submitAnswer ==================

    @Test
    void submitAnswer_success() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setStatus(InterviewEntity.InterviewStatus.IN_PROGRESS);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));
        when(questionRepository.findById(100L)).thenReturn(Optional.of(question));

        AnswerEntity saved = new AnswerEntity();
        saved.setId(500L);
        saved.setInterview(interview);
        saved.setQuestion(question);
        saved.setCandidateAnswer("answer");
        when(answerRepository.save(any(AnswerEntity.class))).thenReturn(saved);

        AnswerDto result = interviewService.submitAnswer(50L, 100L, "answer");

        assertThat(result).isNotNull();
        assertThat(result.getAnswerId()).isEqualTo(500L);
        assertThat(result.getCandidateAnswer()).isEqualTo("answer");
        assertThat(result.getAiScore()).isNull();
        assertThat(result.getHrScore()).isNull();
    }

    @Test
    void submitAnswer_interviewNotActive_throws() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setStatus(InterviewEntity.InterviewStatus.COMPLETED);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));

        assertThatThrownBy(() -> interviewService.submitAnswer(50L, 100L, "answer"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Interview is not active");

        verify(answerRepository, never()).save(any());
    }

    @Test
    void submitAnswer_questionNotFound_throws() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setStatus(InterviewEntity.InterviewStatus.IN_PROGRESS);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));
        when(questionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.submitAnswer(50L, 999L, "answer"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Question not found");
    }

    // ================== finishInterview ==================

    @Test
    void finishInterview_success() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setCandidate(candidate);
        interview.setStatus(InterviewEntity.InterviewStatus.IN_PROGRESS);

        AnswerEntity a1 = new AnswerEntity();
        a1.setFinalScore(8);
        AnswerEntity a2 = new AnswerEntity();
        a2.setFinalScore(6);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByInterviewId(50L)).thenReturn(List.of(a1, a2));
        when(interviewRepository.save(any(InterviewEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        InterviewResultDto result = interviewService.finishInterview(50L);

        assertThat(result.getTotalScore()).isEqualTo(70); // (8+6)/2 * 10
        assertThat(result.getStatus()).isEqualTo("COMPLETED");
        assertThat(interview.getEndTime()).isNotNull();
    }

    @Test
    void finishInterview_alreadyCompleted_throws() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setStatus(InterviewEntity.InterviewStatus.COMPLETED);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));

        assertThatThrownBy(() -> interviewService.finishInterview(50L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already completed");
    }

    @Test
    void finishInterview_noAnswers_throws() {
        InterviewEntity interview = new InterviewEntity();
        interview.setId(50L);
        interview.setStatus(InterviewEntity.InterviewStatus.IN_PROGRESS);

        when(interviewRepository.findById(50L)).thenReturn(Optional.of(interview));
        when(answerRepository.findByInterviewId(50L)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> interviewService.finishInterview(50L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("No answers");
    }

    // ================== getAnswersByCandidate ==================

    @Test
    void getAnswersByCandidate_returnsList() {
        AnswerEntity a = new AnswerEntity();
        a.setId(500L);
        a.setQuestion(question);
        a.setCandidateAnswer("answer");
        a.setAiScore(7);
        a.setHrScore(8);
        a.setFinalScore(8);

        when(answerRepository.findByCandidateId(1L)).thenReturn(List.of(a));

        List<AnswerDto> result = interviewService.getAnswersByCandidate(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAiScore()).isEqualTo(7);
        assertThat(result.get(0).getHrScore()).isEqualTo(8);
        assertThat(result.get(0).getFinalScore()).isEqualTo(8);
    }
}
