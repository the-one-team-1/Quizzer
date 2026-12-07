
package fi.haaga_helia.quizzer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

        if (!quizRepository.existsById(quizId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Quiz not found");
        }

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

        validateReviewRequest(request);

        var quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        Review review = new Review(
                request.name().trim(),
                request.rating(),
                request.comment().trim(),
                quiz);

        reviewRepository.save(review);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Edit an existing review
    @PutMapping("/{reviewId}")
    public ResponseEntity<Void> updateReview(
            @PathVariable Long quizId,
            @PathVariable Long reviewId,
            @RequestBody ReviewRequest request) {

        validateReviewRequest(request);

        Review review = findReviewForQuiz(quizId, reviewId);

        review.setName(request.name().trim());
        review.setRating(request.rating());
        review.setComment(request.comment().trim());

        reviewRepository.save(review);

        return ResponseEntity.noContent().build();
    }

    // Delete an existing review
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long quizId,
            @PathVariable Long reviewId) {

        Review review = findReviewForQuiz(quizId, reviewId);

        reviewRepository.delete(review);

        return ResponseEntity.noContent().build();
    }

    // Validate review data before saving
    private void validateReviewRequest(ReviewRequest request) {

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
    }

    // Find a review and verify that it belongs to the requested quiz
    private Review findReviewForQuiz(Long quizId, Long reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getQuiz().getId().equals(quizId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Review not found");
        }

        return review;
    }
}
