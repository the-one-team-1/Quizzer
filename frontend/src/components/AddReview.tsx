import { useState } from "react";
import { submitReview } from "../services/api";

type Review = {
    name: string;
    rating: number;
    comment: string;
};

type AddReviewProps = {
    quizId: number;
    quizName: string;
}

export default function AddReview(
    { quizId, quizName }: AddReviewProps) {
    const [review, setReview] = useState<Review>({
        name: "",
        rating: 0,
        comment: "",
    });
    const [message, setMessage] = useState("");

    const handleSubmit = async () => {
        const name = review.name.trim();
        const comment = review.comment.trim();

        if (!name || review.rating < 1 || review.rating > 5 || !comment) {
            setMessage("Please enter a nickname, choose a rating, and write a review.");
            return;
        }
        try {
            await submitReview(quizId, {
                name: review.name.trim(),
                rating: review.rating,
                comment: review.comment.trim(),
            });

            setMessage("Review submitted successfully.");
            setReview({ name: "", rating: 0, comment: "" });
        } catch {
            setMessage("Could not submit the review. Please try again.");
        }
    };

    return (
        <div className="review-form">
            <h2>Add a Review for "{quizName}"</h2>

            <label className="review-field">
                <span>Nickname *</span>
                <input
                    className="review-name"
                    type="text"
                    placeholder=""
                    value={review.name}
                    onChange={(e) => setReview({ ...review, name: e.target.value })}
                />
            </label>

            <div className="review-field">
                <span>Rating *</span>
                <div className="review-stars">
                    <label className="review-rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={1}
                            checked={review.rating === 1}
                            onChange={() => setReview({ ...review, rating: 1 })}
                        />
                        <span>1 - Useless</span>
                    </label>

                    <label className="review-rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={2}
                            checked={review.rating === 2}
                            onChange={() => setReview({ ...review, rating: 2 })}
                        />
                        <span>2 - Poor</span>
                    </label>

                    <label className="review-rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={3}
                            checked={review.rating === 3}
                            onChange={() => setReview({ ...review, rating: 3 })}
                        />
                        <span>3 - OK</span>
                    </label>

                    <label className="review-rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={4}
                            checked={review.rating === 4}
                            onChange={() => setReview({ ...review, rating: 4 })}
                        />
                        <span>4 - Good</span>
                    </label>

                    <label className="review-rating-option">
                        <input
                            type="radio"
                            name="rating"
                            value={5}
                            checked={review.rating === 5}
                            onChange={() => setReview({ ...review, rating: 5 })}
                        />
                        <span>5 - Excellent</span>
                    </label>
                </div>
            </div>

            <label className="review-field">
                <span>Review *</span>
                <textarea
                    placeholder="Write your review"
                    rows={6}
                    value={review.comment}
                    onChange={(e) => setReview({ ...review, comment: e.target.value })}
                />
            </label>

            <button type="button" onClick={handleSubmit}>Submit</button>
            {message && <p role="status">{message}</p>}
        </div>
    );
}
