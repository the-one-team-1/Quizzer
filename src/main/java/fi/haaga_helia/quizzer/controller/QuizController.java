package fi.haaga_helia.quizzer.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fi.haaga_helia.quizzer.dto.ApiDto.QuestionDto;
import fi.haaga_helia.quizzer.dto.ApiDto.QuestionResultDto;
import fi.haaga_helia.quizzer.dto.ApiDto.QuizDto;
import fi.haaga_helia.quizzer.exception.BadRequestException;
import fi.haaga_helia.quizzer.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// Student REST API for quizzes (published quizzes only)
@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quizzes", description = "Published quizzes, their questions and their results")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    // GET /api/quizzes/published -> same list as GET /api/quizzes
    @Operation(
        summary = "Get all published quizzes (alternative path)",
        description = "Returns the same list as GET /api/quizzes: only quizzes that the teacher has published"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Published quizzes retrieved successfully")
    })
    @GetMapping("/published")
    public List<QuizDto> getPublishedQuizzes() {
        return quizService.getPublishedQuizzes();
    }

    // GET /api/quizzes -> all published quizzes, with or without a category
    @Operation(
        summary = "Get all published quizzes",
        description = "Returns all published quizzes with their category. Unpublished quizzes are not included."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Published quizzes retrieved successfully")
    })
    @GetMapping
    public List<QuizDto> getQuizzes() {
        return quizService.getPublishedQuizzes();
    }

    // GET /api/quizzes/{id}
    @Operation(
        summary = "Get a quiz by id",
        description = "Returns the published quiz with the provided id"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Quiz with the provided id retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Quiz id is not a positive number"),
        @ApiResponse(responseCode = "404", description = "Quiz with the provided id does not exist or is not published")
    })
    @GetMapping("/{id}")
    public QuizDto getQuiz(@PathVariable Long id) {

        if (id <= 0) {
            throw new BadRequestException(
                "Quiz id must be positive"
            );
        }
        return quizService.getPublishedQuiz(id);
    }

    // GET /api/quizzes/{id}/questions -> questions with answer options (no correct flag)
    @Operation(
        summary = "Get the questions of a quiz",
        description = "Returns the questions of the published quiz with their answer options. "
            + "Whether an answer option is correct is not included, so students can't see the answers."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Questions of the quiz retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Quiz with the provided id does not exist or is not published")
    })
    @GetMapping("/{id}/questions")
    public List<QuestionDto> getQuestions(@PathVariable Long id) {
        return quizService.getQuestions(id);
    }

    // GET /api/quizzes/{id}/results -> answer counts per question
    @Operation(
        summary = "Get the results of a quiz",
        description = "Returns the total number of answers and the number of correct and wrong answers "
            + "for each question of the quiz, based on the answers submitted by students"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Results of the quiz retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Quiz with the provided id does not exist or is not published")
    })
    @GetMapping("/{id}/results")
    public List<QuestionResultDto> getResults(@PathVariable Long id) {
        return quizService.getResults(id);
    }
}
