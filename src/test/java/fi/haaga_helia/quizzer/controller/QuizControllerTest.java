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

import fi.haaga_helia.quizzer.model.AnswerOption;
import fi.haaga_helia.quizzer.model.Question;
import fi.haaga_helia.quizzer.model.Quiz;
import fi.haaga_helia.quizzer.repository.AnswerOptionRepository;
import fi.haaga_helia.quizzer.repository.AnswerRepository;
import fi.haaga_helia.quizzer.repository.CategoryRepository;
import fi.haaga_helia.quizzer.repository.QuestionRepository;
import fi.haaga_helia.quizzer.repository.QuizRepository;
import fi.haaga_helia.quizzer.repository.ReviewRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class QuizControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ReviewRepository reviewRepository;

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
    public void getAllQuizzesReturnsEmptyListWhenNoQuizzesExist() throws Exception {
        this.mockMvc.perform(get("/api/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    public void getAllQuizzesReturnsListOfQuizzesWhenPublishedQuizzesExist() throws Exception {
        Quiz firstQuiz = new Quiz("Java Basics", "Java quiz", "SWD4TA020", true, LocalDateTime.now(), null);
        Quiz secondQuiz = new Quiz("SQL Basics", "SQL quiz", "SWD4TA020", true, LocalDateTime.now(), null);
        quizRepository.save(firstQuiz);
        quizRepository.save(secondQuiz);

        this.mockMvc.perform(get("/api/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Java Basics"))
                .andExpect(jsonPath("$[1].name").value("SQL Basics"));
    }

    @Test
    public void getAllQuizzesDoesNotReturnUnpublishedQuizzes() throws Exception {
        Quiz publishedQuiz = new Quiz("Java Basics", "Java quiz", "SWD4TA020", true, LocalDateTime.now(), null);
        Quiz unpublishedQuiz = new Quiz("Draft Quiz", "Not ready yet", "SWD4TA020", false, LocalDateTime.now(), null);
        quizRepository.save(publishedQuiz);
        quizRepository.save(unpublishedQuiz);

        this.mockMvc.perform(get("/api/quizzes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Java Basics"));
    }

    @Test
    public void getQuestionsByQuizIdReturnsEmptyListWhenQuizDoesNotHaveQuestions() throws Exception {
        Quiz quiz = new Quiz("Java Basics", "Java quiz", "SWD4TA020", true, LocalDateTime.now(), null);
        quizRepository.save(quiz);

        this.mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    public void getQuestionsByQuizIdReturnsListOfQuestionsWhenQuizHasQuestions() throws Exception {
        Quiz quiz = new Quiz("Java Basics", "Java quiz", "SWD4TA020", true, LocalDateTime.now(), null);
        quizRepository.save(quiz);

        Question question = new Question();
        question.setQuestionText("What is 2 + 2?");
        question.setQuiz(quiz);
        questionRepository.save(question);

        AnswerOption rightOption = new AnswerOption();
        rightOption.setOptionText("4");
        rightOption.setCorrect(true);
        rightOption.setQuestion(question);
        answerOptionRepository.save(rightOption);

        AnswerOption wrongOption = new AnswerOption();
        wrongOption.setOptionText("5");
        wrongOption.setCorrect(false);
        wrongOption.setQuestion(question);
        answerOptionRepository.save(wrongOption);

        this.mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].questionText").value("What is 2 + 2?"))
                .andExpect(jsonPath("$[0].answerOptions", hasSize(2)))
                .andExpect(jsonPath("$[0].answerOptions[0].optionText").value("4"))
                .andExpect(jsonPath("$[0].answerOptions[1].optionText").value("5"));
    }

    @Test
    public void getQuestionsByQuizIdReturnsErrorWhenQuizDoesNotExist() throws Exception {
        this.mockMvc.perform(get("/api/quizzes/999999/questions"))
                .andExpect(status().isNotFound());
    }
}
