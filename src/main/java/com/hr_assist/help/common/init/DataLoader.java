package com.hr_assist.help.common.init;


import com.hr_assist.help.feature.interview.entity.CategoryEntity;
import com.hr_assist.help.feature.interview.entity.QuestionEntity;
import com.hr_assist.help.feature.interview.repository.QuestionRepository;
import com.hr_assist.help.feature.interview.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final CategoryService categoryService;
    private final QuestionRepository questionRepository;

    @Override
    public void run(String... args) {
        // Check if question exits not doubled
        if (questionRepository.count() > 0) {
            return;
        }

        // create category
        CategoryEntity java = categoryService.createCategory("Java", null);
        CategoryEntity oop = categoryService.createCategory("OOP", null);
        CategoryEntity core = categoryService.createCategory("Core", java);
        CategoryEntity collections = categoryService.createCategory("Collections", core);
        

        CategoryEntity spring = categoryService.createCategory("Spring Boot", null);
        CategoryEntity mvc = categoryService.createCategory("MVC", spring);
        CategoryEntity data = categoryService.createCategory("Data", spring);

        // Java Core
        saveQuestion("Что такое ArrayList?", "Динамический массив", core, 2);
        saveQuestion("Что такое LinkedList?", "Двусвязный список", core, 3);
        saveQuestion("В чем разница между ArrayList и LinkedList?", "Производительность и структура данных", core, 4);
        saveQuestion("Что такое HashMap?", "Коллекция для хранения пар ключ-значение", collections, 3);
        saveQuestion("Что такое ООП?", "Объектно-ориентированное программирование", oop, 2);
        saveQuestion("Назовите принципы ООП", "Наследование, инкапсуляция, полиморфизм, абстракция", oop, 4);

        // Spring Boot
        saveQuestion("Что такое Spring Boot?", "Фреймворк для упрощения разработки Spring-приложений", spring, 2);
        saveQuestion("Что такое Dependency Injection?", "Внедрение зависимостей", spring, 3);
        saveQuestion("Как работает @RestController?", "Аннотация для REST-контроллеров", mvc, 3);
        saveQuestion("Что такое Spring Data JPA?", "Упрощение работы с JPA", data, 3);

        System.out.println("База данных заполнена категориями и вопросами.");
    }

    private void saveQuestion(String text, String expectedAnswer, CategoryEntity category, int difficulty) {
        QuestionEntity q = new QuestionEntity();
        q.setText(text);
        q.setExpectedAnswer(expectedAnswer);
        q.setCategory(category);
        q.setDifficulty(difficulty);
        questionRepository.save(q);
    }
}