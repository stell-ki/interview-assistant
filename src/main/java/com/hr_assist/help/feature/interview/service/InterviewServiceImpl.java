package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.dto.*;
import com.hr_assist.help.feature.interview.entity.*;
import com.hr_assist.help.feature.interview.repository.*;
import com.hr_assist.help.feature.user.entity.UserEntity;
import com.hr_assist.help.feature.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService; // for get Category
    private final AiEvaluationService aiEvaluationService;

    @Override
    @Transactional
    public InterviewSessionDto startInterview(Long candidateId, String categoryPath, int questionCount, String language) {
        UserEntity candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));

        CategoryEntity category = categoryService.getCategoryByPath(categoryPath);

        // Получаем случайные вопросы с переводами
        // 1) берём случайные ID порциями по N — БД делает RANDOM()
        List<Long> ids = questionRepository.findRandomIdsByCategoryPath(category.getPath(), questionCount);

        if (ids.size() < questionCount) {
            throw new RuntimeException("Not enough questions in category: " + categoryPath
                    + " (found " + ids.size() + ", need " + questionCount + ")");
        }

        // 2) подгружаем сущности с переводами одним запросом
        List<QuestionEntity> questions = questionRepository.findByIdsWithTranslations(ids);
        if (questions.isEmpty()) {
            throw new RuntimeException("No questions found for category path: " + categoryPath);
        }

        // Создаём интервью
        InterviewEntity interview = new InterviewEntity();
        interview.setCandidate(candidate);
        interview.setStatus(InterviewEntity.InterviewStatus.IN_PROGRESS);
        interview.setStartTime(LocalDateTime.now());
        interview = interviewRepository.save(interview);

        // Формируем DTO, выбирая перевод для указанного языка
        List<QuestionDto> questionDtos = questions.stream().map(q -> {
            String text = q.getTranslations().stream()
                    .filter(t -> t.getLanguageCode().equals(language))
                    .map(QuestionTranslationEntity::getText)
                    .findFirst()
                    .orElseGet(() -> q.getTranslations().stream()
                            .findFirst()
                            .map(QuestionTranslationEntity::getText)
                            .orElse("No translation"));
            return new QuestionDto(q.getId(), text, null); //without answer
        }).collect(Collectors.toList());

        // Получаем название категории на нужном языке
        String categoryName = category.getTranslations().stream()
                .filter(t -> t.getLanguageCode().equals(language))
                .map(CategoryTranslationEntity::getName)
                .findFirst()
                .orElse(category.getPath());

        return InterviewSessionDto.builder()
                .interviewId(interview.getId())
                .category(categoryName)
                .questions(questionDtos)
                .build();
    }

    @Override
    @Transactional
    public AnswerDto submitAnswer(Long interviewId, Long questionId, String candidateAnswer) {
        InterviewEntity interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));
        if (interview.getStatus() != InterviewEntity.InterviewStatus.IN_PROGRESS) {
            throw new RuntimeException("Interview is not active");
        }

        QuestionEntity question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        // 1. Берём текст вопроса и эталон (по умолчанию "en", либо добавь параметр language)
        String language = "en"; // пока хардкод, позже можно добавить в сигнатуру
        String questionText = question.getTranslations().stream()
                .filter(t -> t.getLanguageCode().equals(language))
                .map(QuestionTranslationEntity::getText)
                .findFirst()
                .orElse("(no translation)");

        String expectedAnswer = question.getTranslations().stream()
                .filter(t -> t.getLanguageCode().equals(language))
                .map(QuestionTranslationEntity::getExpectedAnswer)
                .findFirst()
                .orElse("");

        // 2. Вызов AI
        AiEvaluationDto ai = aiEvaluationService.evaluate(questionText, expectedAnswer, candidateAnswer);

        // 3. Сохранение ответа с оценкой AI
        AnswerEntity answer = new AnswerEntity();
        answer.setInterview(interview);
        answer.setQuestion(question);
        answer.setCandidateAnswer(candidateAnswer);
        answer.setAiScore(ai.getScore());
        answer.setAiFeedback(ai.getFeedback());
        answer.setAiEvaluatedAt(LocalDateTime.now());
        answer.setFinalScore(ai.getScore()); // пока HR не проверил — финал = AI

        answer = answerRepository.save(answer);

        return new AnswerDto(
                answer.getId(),
                questionId,
                candidateAnswer,
                answer.getAiScore(),
                answer.getAiFeedback(),
                answer.getAiEvaluatedAt(),
                answer.getHrScore(),
                answer.getHrFeedback(),
                answer.getHrEvaluatedAt(),
                answer.getFinalScore()
        );
    }

    @Override
    @Transactional
    public InterviewResultDto finishInterview(Long interviewId) {
        InterviewEntity interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (interview.getStatus() == InterviewEntity.InterviewStatus.COMPLETED) {
            throw new RuntimeException("Interview already completed");
        }

        List<AnswerEntity> answers = answerRepository.findByInterviewId(interviewId);
        if (answers.isEmpty()) {
            throw new RuntimeException("No answers submitted");
        }

        //average score
        double avgScore = answers.stream()
                .mapToInt(a -> a.getFinalScore() != null ? a.getFinalScore() : 0)
                .average()
                .orElse(0);

        interview.setTotalScore((int) Math.round(avgScore * 10)); // 0-100
        interview.setStatus(InterviewEntity.InterviewStatus.COMPLETED);
        interview.setEndTime(LocalDateTime.now());
        interview = interviewRepository.save(interview);

        return InterviewResultDto.builder()
                .interviewId(interview.getId())
                .candidateId(interview.getCandidate().getId())
                .totalScore(interview.getTotalScore())
                .status(interview.getStatus().name())
                .build();
    }

    @Override
    public List<AnswerDto> getAnswersByCandidate(Long candidateId) {
        List<AnswerEntity> answers = answerRepository.findByCandidateId(candidateId);
        return answers.stream()
                .map(a -> new AnswerDto(
                        a.getId(),
                        a.getQuestion().getId(),
                        a.getCandidateAnswer(),
                        a.getAiScore(),
                        a.getAiFeedback(),
                        a.getAiEvaluatedAt(),
                        a.getHrScore(),
                        a.getHrFeedback(),
                        a.getHrEvaluatedAt(),
                        a.getFinalScore()
                ))
                .collect(Collectors.toList());
    }

}
