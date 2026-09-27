package com.hr_assist.help.common.init;


import com.hr_assist.help.feature.interview.entity.*;
import com.hr_assist.help.feature.interview.repository.InterviewTemplateRepository;
import com.hr_assist.help.feature.interview.repository.QuestionRepository;
import com.hr_assist.help.feature.interview.repository.QuestionTranslationRepository;
import com.hr_assist.help.feature.interview.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final CategoryService categoryService;
    private final QuestionRepository questionRepository;
    private final QuestionTranslationRepository translationRepository;
    private final InterviewTemplateRepository interviewTemplateRepository;

    @Override
    public void run(String... args) {
        // Check if question exits not doubled
        if (questionRepository.count() > 0) {
            return;
        }

        // create category
        Map<String, String> javaNames = new HashMap<>();
        javaNames.put("en", "Java");
        javaNames.put("ru", "Java");
        CategoryEntity java = categoryService.createCategory("/Java", null, javaNames, null);

        Map<String, String> oopNames = new HashMap<>();
        oopNames.put("en", "OOP");
        oopNames.put("ru", "ООП");
        CategoryEntity oop = categoryService.createCategory("/OOP", null, oopNames, null);

        Map<String, String> coreNames = new HashMap<>();
        coreNames.put("en", "Core");
        coreNames.put("ru", "Основы");
        CategoryEntity core = categoryService.createCategory("/Java/Core", java, coreNames, null);

        Map<String, String> collectionsNames = new HashMap<>();
        collectionsNames.put("en", "Collections");
        collectionsNames.put("ru", "Коллекции");
        CategoryEntity collections = categoryService.createCategory("/Java/Core/Collections", core, collectionsNames, null);

        Map<String, String> springNames = new HashMap<>();
        springNames.put("en", "Spring Boot");
        springNames.put("ru", "Spring Boot");
        CategoryEntity spring = categoryService.createCategory("/SpringBoot", null, springNames, null);

        Map<String, String> mvcNames = new HashMap<>();
        mvcNames.put("en", "MVC");
        mvcNames.put("ru", "MVC");
        CategoryEntity mvc = categoryService.createCategory("/SpringBoot/MVC", spring, mvcNames, null);

        Map<String, String> dataNames = new HashMap<>();
        dataNames.put("en", "Data");
        dataNames.put("ru", "Данные");
        CategoryEntity data = categoryService.createCategory("/SpringBoot/Data", spring, dataNames, null);

        // --- Вопросы с переводами ---
        createQuestionWithTranslation(
                "What is ArrayList?",
                "ArrayList is a dynamic array.",
                "Что такое ArrayList?",
                "Динамический массив",
                core, 2
        );
        createQuestionWithTranslation(
                "What is LinkedList?",
                "LinkedList is a doubly-linked list.",
                "Что такое LinkedList?",
                "Двусвязный список",
                core, 3
        );
        createQuestionWithTranslation(
                "What is the difference between ArrayList and LinkedList?",
                "Performance and data structure.",
                "В чем разница между ArrayList и LinkedList?",
                "Производительность и структура данных",
                core, 4
        );
        createQuestionWithTranslation(
                "What is HashMap?",
                "A collection for storing key-value pairs.",
                "Что такое HashMap?",
                "Коллекция для хранения пар ключ-значение",
                collections, 3
        );
        createQuestionWithTranslation(
                "What is OOP?",
                "Object-oriented programming.",
                "Что такое ООП?",
                "Объектно-ориентированное программирование",
                oop, 2
        );
        createQuestionWithTranslation(
                "Name the principles of OOP.",
                "Inheritance, encapsulation, polymorphism, abstraction.",
                "Назовите принципы ООП",
                "Наследование, инкапсуляция, полиморфизм, абстракция",
                oop, 4
        );

        // Spring Boot
        createQuestionWithTranslation(
                "What is Spring Boot?",
                "A framework for simplifying Spring application development.",
                "Что такое Spring Boot?",
                "Фреймворк для упрощения разработки Spring-приложений",
                spring, 2
        );
        createQuestionWithTranslation(
                "What is Dependency Injection?",
                "A pattern where objects receive their dependencies from an external source.",
                "Что такое Dependency Injection?",
                "Внедрение зависимостей",
                spring, 3
        );
        createQuestionWithTranslation(
                "How does @RestController work?",
                "An annotation for REST controllers.",
                "Как работает @RestController?",
                "Аннотация для REST-контроллеров",
                mvc, 3
        );
        createQuestionWithTranslation(
                "What is Spring Data JPA?",
                "Simplifies JPA usage.",
                "Что такое Spring Data JPA?",
                "Упрощение работы с JPA",
                data, 3
        );

        // --- Шаблон интервью "Java Junior" ---
        if (interviewTemplateRepository.count() == 0) {
            InterviewTemplateEntity template = new InterviewTemplateEntity();
            template.setName("Java Junior Developer");
            template.setDescription("Базовое интервью по Java Core, коллекциям и ООП");
            template.setTotalQuestions(7);
            template.setCreatedAt(LocalDateTime.now());
            // createdBy пока null, либо найдите HR-пользователя

            // Правила
            InterviewTemplateRuleEntity rule1 = new InterviewTemplateRuleEntity();
            rule1.setTemplate(template);
            rule1.setCategory(core);
            rule1.setQuestionCount(3);

            InterviewTemplateRuleEntity rule2 = new InterviewTemplateRuleEntity();
            rule2.setTemplate(template);
            rule2.setCategory(collections);
            rule2.setQuestionCount(2);

            InterviewTemplateRuleEntity rule3 = new InterviewTemplateRuleEntity();
            rule3.setTemplate(template);
            rule3.setCategory(oop);
            rule3.setQuestionCount(2);

            template.setRules(List.of(rule1, rule2, rule3));
            interviewTemplateRepository.save(template);

            System.out.println("Шаблон интервью 'Java Junior Developer' создан.");
        }

        System.out.println("База данных заполнена категориями и вопросами.");
    }

    private void createQuestionWithTranslation(
    		String textEn,
    		String answerEn,
            String textRu,
            String answerRu,
            CategoryEntity category,
            int difficulty ) {
    			QuestionEntity q = new QuestionEntity();
    			q.setCategory(category);
    			q.setDifficulty(difficulty);
    			questionRepository.save(q);

    			// Английский перевод
    			QuestionTranslationEntity en = new QuestionTranslationEntity();
    			en.setQuestion(q);
    			en.setLanguageCode("en");
    			en.setText(textEn);
    			en.setExpectedAnswer(answerEn);
    			translationRepository.save(en);

    			// Русский перевод
    			QuestionTranslationEntity ru = new QuestionTranslationEntity();
    			ru.setQuestion(q);
    			ru.setLanguageCode("ru");
    			ru.setText(textRu);
    			ru.setExpectedAnswer(answerRu);
    			translationRepository.save(ru);
    }
}