import { useState } from "react";

type Review = {
    name: string;
    rating: number;
    comment: string;
};

export default function AddReview() {
    const [review, setReview] = useState<Review>({
        name: "",
        rating: 0,
        comment: "",
    });

    const handleSubmit = () => {
        console.log("Review submitted:", {
            name: review.name || "Anonymous",
            rating: review.rating,
            comment: review.comment,
        });

        setReview({ name: "", rating: 0, comment: "" });
    };

    return (
        <div className="review-form">
            <h2>Add a review</h2>

            <label className="review-field">
                <span>Name</span>
                <input
                    className="review-name"
                    type="text"
                    placeholder="Anonymous"
                    value={review.name}
                    onChange={(e) => setReview({ ...review, name: e.target.value })}
                />
            </label>

            <div className="review-field">
                <span>Rating</span>
                <div className="review-stars">
                    {[1, 2, 3, 4, 5].map((star) => (
                        <button
                            className="review-star"
                            key={star}
                            type="button"
                            aria-label={`Rate ${star} out of 5`}
                            onClick={() => setReview({ ...review, rating: star })}
                        >
                            {star <= review.rating ? "★" : "☆"}
                        </button>
                    ))}
                </div>
            </div>

            <label className="review-field">
                <span>Comment</span>
                <textarea
                    placeholder="Write your review"
                    rows={6}
                    value={review.comment}
                    onChange={(e) => setReview({ ...review, comment: e.target.value })}
                />
            </label>

            <button type="button" onClick={handleSubmit}>Submit</button>
        </div>
    );
}
