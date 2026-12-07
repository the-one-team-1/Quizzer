import { useEffect, useRef, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getQuestions, getQuiz } from "../services/api";
import type { Question, Quiz } from "../types";
import QuestionCard from "../components/QuestionCard";
import { byDifficulty, formatDate } from "../utils";
import { ErrorMessage, Loading } from "../components/Status";
import AddReview from "../components/AddReview";
import ReviewList from "../components/ReviewList";

// Take a quiz: one question at a time, then a summary of your own score.
export default function QuizPage() {
  const quizId = Number(useParams().quizId);

  const [quiz, setQuiz] = useState<Quiz | null>(null);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [current, setCurrent] = useState(0);
  const [currentAnswerCorrect, setCurrentAnswerCorrect] =
    useState<boolean | null>(null);
  const [score, setScore] = useState(0);
  const [finished, setFinished] = useState(false);
  const [error, setError] = useState("");

  // Used to refresh the review list after a new review is submitted.
  const [reviewRefreshKey, setReviewRefreshKey] = useState(0);

  // Reference to the student reviews section for automatic scrolling.
  const reviewsRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    Promise.all([getQuiz(quizId), getQuestions(quizId)])
      .then(([loadedQuiz, loadedQuestions]) => {
        setQuiz(loadedQuiz);

        // Sort questions from easiest to hardest.
        setQuestions(
          [...loadedQuestions].sort((a, b) =>
            byDifficulty(a.difficulty, b.difficulty)
          )
        );
      })
      .catch((e: Error) => setError(e.message));
  }, [quizId]);

  if (error) return <ErrorMessage message={error} />;
  if (!quiz) return <Loading />;

  const total = questions.length;
  const answered = currentAnswerCorrect !== null;
  const doneCount = finished
    ? total
    : current + (answered ? 1 : 0);

  const percent =
    total === 0 ? 0 : Math.round((doneCount / total) * 100);

  const isLast = current + 1 >= total;

  function handleAnswered(correct: boolean) {
    setScore(
      (value) =>
        value - (currentAnswerCorrect ? 1 : 0) +
        (correct ? 1 : 0)
    );

    setCurrentAnswerCorrect(correct);
  }

  function handleNext() {
    if (isLast) {
      setFinished(true);
    } else {
      setCurrent(current + 1);
      setCurrentAnswerCorrect(null);
    }
  }

  function handleRestart() {
    setCurrent(0);
    setCurrentAnswerCorrect(null);
    setScore(0);
    setFinished(false);
  }

  // Refresh reviews and scroll to the reviews section after submission.
  function handleReviewSubmitted() {
    setReviewRefreshKey((value) => value + 1);

    reviewsRef.current?.scrollIntoView({
      behavior: "smooth",
      block: "start",
    });
  }

  return (
    <>
      <Link className="back" to="/">
        ← All quizzes
      </Link>

      <section className="hero small">
        <p className="eyebrow">
          {quiz.courseCode}
          {quiz.category && <> · {quiz.category.name}</>}
          {" · Added on "}
          {formatDate(quiz.createdAt)}
        </p>

        <h1>{quiz.name}</h1>
        <p>{quiz.description}</p>
      </section>

      {/* Display reviews submitted by other students. */}
      <div ref={reviewsRef} id="student-reviews">
        <ReviewList
          quizId={quiz.id}
          refreshKey={reviewRefreshKey}
        />
      </div>

      {total === 0 && (
        <p className="empty">
          This quiz has no questions yet.
        </p>
      )}

      {total > 0 && (
        <div
          className="progress"
          role="progressbar"
          aria-label="Quiz progress"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={percent}
        >
          <div style={{ width: percent + "%" }} />
        </div>
      )}

      {total > 0 && !finished && (
        <>
          <QuestionCard
            key={questions[current].id}
            question={questions[current]}
            number={current + 1}
            total={total}
            onAnswered={handleAnswered}
          />

          {answered && (
            <div className="quiz-actions">
              <button type="button" onClick={handleNext}>
                {isLast ? "Finish quiz" : "Next question →"}
              </button>
            </div>
          )}
        </>
      )}

      {finished && (
        <section className="panel">
          <h2>Quiz finished</h2>

          <div className="stats">
            <div className="stat">
              <strong>{total}</strong>
              <span>Questions</span>
            </div>

            <div className="stat">
              <strong>{score}</strong>
              <span>Correct</span>
            </div>

            <div className="stat">
              <strong>{total - score}</strong>
              <span>Wrong</span>
            </div>
          </div>

          <p className="next-step">
            <button type="button" onClick={handleRestart}>
              Try again
            </button>
          </p>

          <p className="next-step">
            <Link to={"/quizzes/" + quiz.id + "/results"}>
              See how everyone answered →
            </Link>
          </p>

          {/* Allow students to submit a review after finishing. */}
          <AddReview
            quizId={quiz.id}
            quizName={quiz.name}
            onSubmitted={handleReviewSubmitted}
          />
        </section>
      )}
    </>
  );
}