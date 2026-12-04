package fi.haaga_helia.quizzer.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fi.haaga_helia.quizzer.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByQuiz_Id(Long quizId);
    
}
