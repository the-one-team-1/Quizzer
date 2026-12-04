package fi.haaga_helia.quizzer.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity 
public class Review {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    @ManyToOne 
    @JoinColumn(name = "quiz_Id", nullable = false)
    private Quiz quiz;

    protected Review() {}
    
    public Review(
            String name, 
            int rating, 
            String comment,
            Quiz quiz
           ) {
        this.name = name;
        this.rating = rating;
        this.comment = comment;
        this.quiz = quiz;
        this.createdAt = LocalDateTime.now();  
    };

    public Long id() {
        return id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public int getRating() {
        return rating;
    }
    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Quiz getQuiz() {
        return quiz;
    }
    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

}
