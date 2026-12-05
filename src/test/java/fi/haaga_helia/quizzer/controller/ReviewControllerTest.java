
package fi.haaga_helia.quizzer.controller;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.haaga_helia.quizzer.model.Quiz;
import fi.haaga_helia.quizzer.model.Review;
import fi.haaga_helia.quizzer.repository.AnswerOptionRepository;
import fi.haaga_helia.quizzer.repository.AnswerRepository;
import fi.haaga_helia.quizzer.repository.CategoryRepository;
import fi.haaga_helia.quizzer.repository.QuestionRepository;
import fi.haaga_helia.quizzer.repository.QuizRepository;
import fi.haaga_helia.quizzer.repository.ReviewRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        answerRepository.deleteAll();
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        reviewRepository.deleteAll();
        quizRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    public void getReviewsReturnsEmptyListWhenQuizHasNoReviews() throws Exception {
        Quiz quiz = new Quiz(
                "Java Basics", "Java quiz", "SWD4TA020",
                true, LocalDateTime.now(), null);

        Quiz savedQuiz = quizRepository.save(quiz);

        mockMvc.perform(get("/api/quizzes/" + savedQuiz.getId() + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    public void getReviewsReturnsReviewsForCorrectQuiz() throws Exception {
        Quiz firstQuiz = quizRepository.save(new Quiz(
                "Java Basics", "Java quiz", "SWD4TA020",
                true, LocalDateTime.now(), null));

        Quiz secondQuiz = quizRepository.save(new Quiz(
                "SQL Basics", "SQL quiz", "SWD4TA020",
                true, LocalDateTime.now(), null));

        reviewRepository.save(new Review(
                "Alex", 5, "Great quiz!", firstQuiz));

        reviewRepository.save(new Review(
                "Sam", 4, "Very useful!", firstQuiz));

        reviewRepository.save(new Review(
                "Taylor", 3, "Could be better.", secondQuiz));

        mockMvc.perform(get("/api/quizzes/" + firstQuiz.getId() + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Alex"))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].comment").value("Great quiz!"))
                .andExpect(jsonPath("$[1].name").value("Sam"))
                .andExpect(jsonPath("$[1].rating").value(4));
    }

    @Test
    public void getReviewsReturnsNotFoundWhenQuizDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/quizzes/99999/reviews"))
                .andExpect(status().isNotFound());
    }
}
