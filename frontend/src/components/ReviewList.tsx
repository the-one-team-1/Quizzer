
import { useEffect, useState } from "react";
import { getReviews } from "../services/api";
import type { Review } from "../types";
import { ErrorMessage, Loading } from "./Status";

interface ReviewListProps {
  quizId: number;
  refreshKey: number;
}

export default function ReviewList({
  quizId,
  refreshKey,
}: ReviewListProps) {
  const [reviews, setReviews] = useState<Review[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    setLoading(true);
    setError("");

    getReviews(quizId)
      .then((data) => setReviews(data))
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [quizId, refreshKey]);

  if (loading) return <Loading />;
  if (error) return <ErrorMessage message={error} />;

  const averageRating =
    reviews.length === 0
      ? 0
      : reviews.reduce(
          (total, review) => total + review.rating,
          0
        ) / reviews.length;

  return (
    <section className="panel">
      <h2>Student reviews</h2>

      <div className="stats">
        <div className="stat">
          <strong>{reviews.length}</strong>
          <span>Total reviews</span>
        </div>

        <div className="stat">
          <strong>
            {reviews.length === 0
              ? "—"
              : averageRating.toFixed(1) + " / 5"}
          </strong>
          <span>Average rating</span>
        </div>
      </div>

      {reviews.length === 0 ? (
        <p className="empty">
          No reviews yet. Be the first to review this quiz!
        </p>
      ) : (
        <div className="review-list">
          {reviews.map((review) => (
            <article className="review-card" key={review.id}>
              <div className="review-header">
                <strong>{review.name}</strong>
                <span>{review.rating} / 5 ★</span>
              </div>

              <p>{review.comment}</p>

              <small>
                {new Date(review.createdAt).toLocaleDateString()}
              </small>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
