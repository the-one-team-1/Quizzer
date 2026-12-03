import { useState } from "react";
import QuizCard from "./QuizCard";

type Review = {
    name: string;
    rating: number;
    comment: string;
};

export default function ReviewCard() {
    const [review, setReview] = useState<Review> ({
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

        setReview({
            name: "",
            rating: 0,
            comment: "",
        });
    }

    return(
        <div>
            <h2>Add a Review for @{QuizCard.name}</h2>

            <input 
                type="text"
                placeholder="Anonymous"
                value={review.name}
                onChange={(e) => setReview({ ...review, name: e.target.value })}
            />

            <div>
                {[1, 2, 3, 4, 5].map((star) => (
                    <button
                        key={star}
                        type="button"
                        onClick={() => setReview({ ...review, rating: star })}
                    >
                        {star <= review.rating ? "★" : "✩"}
                    </button>
                ))}
            </div>

            <textarea 
                placeholder="Write your review" 
                value={review.comment}
                onChange={(e) => setReview({ ...review, comment: e.target.value})}
            />
            
            <button onClick={handleSubmit}>Submit</button>
        </div>
    )
}