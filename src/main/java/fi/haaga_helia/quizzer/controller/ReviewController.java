package fi.haaga_helia.quizzer.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fi.haaga_helia.quizzer.dto.ApiDto.ReviewRequest;
import fi.haaga_helia.quizzer.model.Review;
import fi.haaga_helia.quizzer.repository.QuizRepository;
import fi.haaga_helia.quizzer.repository.ReviewRepository;

@RestController
@RequestMapping("/api/quizzes/{quizId}/reviews")
public class ReviewController {

private final ReviewRepository reviewRepository;
private final QuizRepository quizRepository;

public ReviewController(ReviewRepository reviewRepository, QuizRepository quizRepository) {
    this.reviewRepository = reviewRepository;
    this.quizRepository = quizRepository;
}

    @PostMapping
    public ResponseEntity<Void> submitReview(
        @PathVariable Long quizId,
        @RequestBody ReviewRequest request) {

        if (request == null
            || request.name() == null || request.name().isBlank()
            || request.rating() == null || request.rating() < 1 || request.rating() > 5
            || request.comment() == null || request.comment().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid name, rating, and comment are required");
        }

        var quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        reviewRepository.save(new Review(
            request.name().trim(),
            request.rating(),
            request.comment().trim(),
            quiz));

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
