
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
  onSubmitted: () => void;
};

export default function AddReview({
  quizId,
  quizName,
  onSubmitted,
}: AddReviewProps) {
  const [review, setReview] = useState<Review>({
    name: "",
    rating: 0,
    comment: "",
  });

  const [message, setMessage] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async () => {
    const name = review.name.trim();
    const comment = review.comment.trim();

    if (!name || review.rating < 1 || review.rating > 5 || !comment) {
      setMessage(
        "Please enter a nickname, choose a rating, and write a review."
      );
      return;
    }

    try {
      setSubmitting(true);
      setMessage("");

      await submitReview(quizId, {
        name,
        rating: review.rating,
        comment,
      });

      setSubmitted(true);
      setMessage("Your review has been submitted successfully.");

      // Tell QuizPage to refresh the review list and scroll to it.
      onSubmitted();
    } catch {
      setMessage("Could not submit the review. Please try again.");
    } finally {
      setSubmitting(false);
    }
  };

  if (submitted) {
    return (
      <div className="review-form">
        <p role="status">{message}</p>
      </div>
    );
  }

  return (
    <div className="review-form">
      <h2>Add a Review for "{quizName}"</h2>

      <label className="review-field">
        <span>Nickname *</span>
        <input
          className="review-name"
          type="text"
          value={review.name}
          onChange={(e) =>
            setReview({ ...review, name: e.target.value })
          }
        />
      </label>

      <div className="review-field">
        <span>Rating *</span>

        <div className="review-stars">
          {[1, 2, 3, 4, 5].map((rating) => (
            <label className="review-rating-option" key={rating}>
              <input
                type="radio"
                name="rating"
                value={rating}
                checked={review.rating === rating}
                onChange={() =>
                  setReview({ ...review, rating })
                }
              />

              <span>
                {rating} - {
                  ["Useless", "Poor", "OK", "Good", "Excellent"][
                    rating - 1
                  ]
                }
              </span>
            </label>
          ))}
        </div>
      </div>

      <label className="review-field">
        <span>Review *</span>
        <textarea
          placeholder="Write your review"
          rows={6}
          value={review.comment}
          onChange={(e) =>
            setReview({ ...review, comment: e.target.value })
          }
        />
      </label>

      <button
        type="button"
        onClick={handleSubmit}
        disabled={submitting}
      >
        {submitting ? "Submitting..." : "Submit"}
      </button>

      {message && <p role="alert">{message}</p>}
    </div>
  );
}
