package fi.haaga_helia.quizzer.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import fi.haaga_helia.quizzer.repository.*;
import fi.haaga_helia.quizzer.model.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AnswerOptionPageControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @BeforeEach
    void SetUp() throws Exception {
        answerRepository.deleteAll();
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    public void createAnswerSavesAnswerForPublishedQuiz() throws Exception {
        Quiz quiz = new Quiz("Programming 101",
                "Programming quiz", "SWD101",
                true, LocalDateTime.now(), null);
        quizRepository.save(quiz);

        Question question = new Question();
        question.setQuestionText("In programming, what does a loop do?");
        question.setQuiz(quiz);
        question = questionRepository.save(question);

        AnswerOption answerOption = new AnswerOption();
        answerOption.setOptionText("Repeats a block of code");
        answerOption.setCorrect(true);
        answerOption.setQuestion(question);
        answerOption = answerOptionRepository.save(answerOption);

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + answerOption.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctOptionIds", hasSize(1)))
                .andExpect(jsonPath("$.correctOptionIds[0]").value(answerOption.getId()));

        assertEquals(1, answerRepository.count());

        Answer savedAnswer = answerRepository.findAll().get(0);
        assertEquals(question.getId(), savedAnswer.getQuestion().getId());
        assertEquals(answerOption.getId(), savedAnswer.getAnswerOption().getId());
        assertTrue(savedAnswer.isCorrect());
    }

    @Test
    public void createAnswerDoesNotSaveAnswerWithoutAnswerOption() throws Exception {
        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":null}"))
                .andExpect(status().isBadRequest());

        assertEquals(0, answerRepository.count());
    }

    @Test
    public void createAnswerDoesNotSaveAnswerForNonExistingAnswerOption() throws Exception {
        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":0}"))
                .andExpect(status().isNotFound());

        assertEquals(0, answerRepository.count());
    }

    @Test
    public void createAnswerDoesNotSaveAnswerForNonPublishedQuiz() throws Exception {
        Quiz quiz = new Quiz("Draft Quiz", "Unpublished quiz", "SWD101",
                false, LocalDateTime.now(), null);
        quiz = quizRepository.save(quiz);

        Question question = new Question();
        question.setQuestionText("In programming, what does a loop do?");
        question.setQuiz(quiz);
        question = questionRepository.save(question);

        AnswerOption answerOption = new AnswerOption();
        answerOption.setOptionText("Repeats a block of code");
        answerOption.setCorrect(true);
        answerOption.setQuestion(question);
        answerOption = answerOptionRepository.save(answerOption);

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + answerOption.getId() + "}"))
                .andExpect(status().isNotFound());

        assertEquals(0, answerRepository.count());
    }
}
