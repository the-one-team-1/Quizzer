
import { useEffect, useState } from "react";
import {
  deleteReview,
  getReviews,
  updateReview,
} from "../services/api";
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
  const [editingReviewId, setEditingReviewId] = useState<number | null>(null);

  const [editName, setEditName] = useState("");
  const [editRating, setEditRating] = useState(0);
  const [editComment, setEditComment] = useState("");

  const [saving, setSaving] = useState(false);
  const [deletingReviewId, setDeletingReviewId] = useState<number | null>(null);
  const [message, setMessage] = useState("");

  async function loadReviews() {
    setLoading(true);
    setError("");

    try {
      const data = await getReviews(quizId);
      setReviews(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not load reviews.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadReviews();
  }, [quizId, refreshKey]);

  function startEditing(review: Review) {
    setEditingReviewId(review.id);
    setEditName(review.name);
    setEditRating(review.rating);
    setEditComment(review.comment);
    setMessage("");
  }

  function cancelEditing() {
    setEditingReviewId(null);
    setEditName("");
    setEditRating(0);
    setEditComment("");
    setMessage("");
  }

  async function handleUpdate(reviewId: number) {
    const name = editName.trim();
    const comment = editComment.trim();

    if (!name || editRating < 1 || editRating > 5 || !comment) {
      setMessage("Please enter a nickname, choose a rating, and write a review.");
      return;
    }

    try {
      setSaving(true);
      setMessage("");

      await updateReview(quizId, reviewId, {
        name,
        rating: editRating,
        comment,
      });

      cancelEditing();
      await loadReviews();
      setMessage("Review updated successfully.");
    } catch (e) {
      setMessage(
        e instanceof Error ? e.message : "Could not update the review."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(reviewId: number) {
    const confirmed = window.confirm(
      "Are you sure you want to delete this review?"
    );

    if (!confirmed) return;

    try {
      setDeletingReviewId(reviewId);
      setMessage("");

      await deleteReview(quizId, reviewId);

      if (editingReviewId === reviewId) {
        cancelEditing();
      }

      await loadReviews();
      setMessage("Review deleted successfully.");
    } catch (e) {
      setMessage(
        e instanceof Error ? e.message : "Could not delete the review."
      );
    } finally {
      setDeletingReviewId(null);
    }
  }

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

      {message && <p role="status">{message}</p>}

      {reviews.length === 0 ? (
        <p className="empty">
          No reviews yet. Be the first to review this quiz!
        </p>
      ) : (
        <div className="review-list">
          {reviews.map((review) => (
            <article className="review-card" key={review.id}>
              {editingReviewId === review.id ? (
                <div className="review-edit-form">
                  <h3>Edit review</h3>

                  <label className="review-field">
                    <span>Nickname</span>
                    <input
                      type="text"
                      value={editName}
                      onChange={(e) => setEditName(e.target.value)}
                    />
                  </label>

                  <div className="review-field">
                    <span>Rating</span>
                    <div className="review-stars">
                      {[1, 2, 3, 4, 5].map((rating) => (
                        <label
                          className="review-rating-option"
                          key={rating}
                        >
                          <input
                            type="radio"
                            name={`rating-${review.id}`}
                            value={rating}
                            checked={editRating === rating}
                            onChange={() => setEditRating(rating)}
                          />
                          <span>{rating} ★</span>
                        </label>
                      ))}
                    </div>
                  </div>

                  <label className="review-field">
                    <span>Review</span>
                    <textarea
                      rows={4}
                      value={editComment}
                      onChange={(e) => setEditComment(e.target.value)}
                    />
                  </label>

                  <div className="review-actions">
                    <button
                      type="button"
                      onClick={() => handleUpdate(review.id)}
                      disabled={saving}
                    >
                      {saving ? "Saving..." : "Save"}
                    </button>

                    <button
                      type="button"
                      onClick={cancelEditing}
                      disabled={saving}
                    >
                      Cancel
                    </button>
                  </div>
                </div>
              ) : (
                <>
                  <div className="review-header">
                    <strong>{review.name}</strong>
                    <span>{review.rating} / 5 ★</span>
                  </div>

                  <p>{review.comment}</p>

                  <small>
                    {new Date(review.createdAt).toLocaleDateString()}
                  </small>

                  <div className="review-actions">
                    <button
                      type="button"
                      onClick={() => startEditing(review)}
                      disabled={deletingReviewId !== null}
                    >
                      Edit
                    </button>

                    <button
                      type="button"
                      onClick={() => handleDelete(review.id)}
                      disabled={deletingReviewId !== null}
                    >
                      {deletingReviewId === review.id
                        ? "Deleting..."
                        : "Delete"}
                    </button>
                  </div>
                </>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
