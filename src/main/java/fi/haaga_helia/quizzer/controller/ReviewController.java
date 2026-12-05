
package fi.haaga_helia.quizzer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fi.haaga_helia.quizzer.dto.ApiDto.ReviewRequest;
import fi.haaga_helia.quizzer.dto.ApiDto.ReviewResponse;
import fi.haaga_helia.quizzer.model.Review;
import fi.haaga_helia.quizzer.repository.QuizRepository;
import fi.haaga_helia.quizzer.repository.ReviewRepository;

@RestController
@RequestMapping("/api/quizzes/{quizId}/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final QuizRepository quizRepository;

    public ReviewController(
            ReviewRepository reviewRepository,
            QuizRepository quizRepository) {
        this.reviewRepository = reviewRepository;
        this.quizRepository = quizRepository;
    }

    // Get all reviews belonging to a quiz
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getReviews(
            @PathVariable Long quizId) {

        // Check whether the quiz exists
        if (!quizRepository.existsById(quizId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Quiz not found");
        }

        // Find reviews belonging to this quiz
        List<ReviewResponse> reviews = reviewRepository.findByQuiz_Id(quizId)
                .stream()
                .map(review -> new ReviewResponse(
                        review.id(),
                        review.getName(),
                        review.getRating(),
                        review.getComment(),
                        review.getCreatedAt()))
                .toList();

        return ResponseEntity.ok(reviews);
    }

    // Submit a new review for a quiz
    @PostMapping
    public ResponseEntity<Void> submitReview(
            @PathVariable Long quizId,
            @RequestBody ReviewRequest request) {

        if (request == null
                || request.name() == null
                || request.name().isBlank()
                || request.rating() == null
                || request.rating() < 1
                || request.rating() > 5
                || request.comment() == null
                || request.comment().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid name, rating, and comment are required");
        }

        var quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        reviewRepository.save(new Review(
                request.name().trim(),
                request.rating(),
                request.comment().trim(),
                quiz));

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
