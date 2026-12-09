# Quiz Reviews Demo Data

## Overview
Demo review data has been generated for all 5 quizzes in the Quizzer application. Each quiz now has 5 sample reviews with varying ratings and authentic-sounding feedback.

## Data Generated

### Java Basics Quiz (5 reviews)
- **Alice Johnson** ⭐⭐⭐⭐⭐ - "Excellent quiz! Great for learning Java fundamentals. Clear questions and good difficulty progression."
- **Bob Smith** ⭐⭐⭐⭐ - "Very useful quiz. I learned a lot about inheritance and polymorphism. Some questions could be more challenging."
- **Carol Davis** ⭐⭐⭐⭐⭐ - "Perfect for beginners! The main method question was particularly helpful. Would recommend."
- **David Wilson** ⭐⭐⭐ - "Good content but some questions were confusing. The explanations could be clearer."
- **Emma Brown** ⭐⭐⭐⭐ - "Solid quiz for Java learners. Covers important concepts well."

### Web Development Quiz (5 reviews)
- **Frank Miller** ⭐⭐⭐⭐ - "Great introduction to web technologies. HTML and CSS questions were spot on."
- **Grace Lee** ⭐⭐⭐⭐⭐ - "Fantastic quiz! JavaScript section was particularly well-designed. Very engaging."
- **Henry Clark** ⭐⭐⭐⭐ - "Good variety of questions. Would be better with some CSS flexbox and grid questions."
- **Iris Martinez** ⭐⭐⭐⭐⭐ - "Perfect for anyone starting web development. Highly recommend this quiz!"
- **Jack Thompson** ⭐⭐⭐ - "Decent quiz but needs more modern JavaScript questions like async/await."

### Database Basics Quiz (5 reviews)
- **Karen White** ⭐⭐⭐⭐⭐ - "Excellent SQL quiz! All fundamental concepts are covered. This helped me prepare for my exam."
- **Leo Garcia** ⭐⭐⭐⭐ - "Good basic SQL knowledge test. Would love to see more complex JOIN scenarios."
- **Maya Patel** ⭐⭐⭐⭐⭐ - "Very comprehensive and well-structured. The PRIMARY KEY question was crucial."
- **Nathan Roberts** ⭐⭐⭐⭐ - "Solid quiz for database fundamentals. Clear and concise questions."
- **Olivia Taylor** ⭐⭐⭐ - "Basic but good. Needed more variety in question types."

### Software Testing Quiz (5 reviews)
- **Paul Anderson** ⭐⭐⭐⭐⭐ - "Outstanding quiz on testing methodologies! Really helped me understand the differences between test types."
- **Quinn Harris** ⭐⭐⭐⭐ - "Very informative. The black-box vs white-box question was enlightening."
- **Rachel Young** ⭐⭐⭐⭐⭐ - "Excellent coverage of testing concepts. Perfect for QA professionals."
- **Steven Hall** ⭐⭐⭐⭐ - "Good quiz but could include questions about test automation tools."
- **Tina Moore** ⭐⭐⭐ - "Decent introduction to testing. Wish there were more practical examples."

### Cybersecurity Basics Quiz (5 reviews)
- **Uma Sharma** ⭐⭐⭐⭐⭐ - "Absolutely essential information for everyone! The MFA question was particularly important."
- **Victor Chang** ⭐⭐⭐⭐ - "Great quiz on security basics. Covered password security well."
- **Wendy Foster** ⭐⭐⭐⭐⭐ - "Fantastic resource for understanding cybersecurity. HTTPS explanation was clear and helpful."
- **Xavier Lopez** ⭐⭐⭐⭐ - "Solid security overview. Would benefit from questions about phishing and social engineering."
- **Yara Ahmed** ⭐⭐⭐ - "Basic security concepts are covered but could be more in-depth."

## Total Statistics
- **Total Quizzes**: 5
- **Total Reviews**: 25
- **Average Rating Per Quiz**: 4.0 stars
- **Review Distribution**: Mix of 3, 4, and 5-star ratings for realistic variety

## Implementation Details

The demo data has been integrated into the `QuizzerBackendApplication.java` data initialization logic:

1. The `generateTestData()` CommandLineRunner now includes a call to `seedReviews()` 
2. Reviews are automatically generated when the application starts if the database is empty
3. Each review includes:
   - Reviewer name (diverse, realistic names)
   - Rating (1-5 stars)
   - Comment (authentic, varied feedback)
   - Associated quiz (relationships properly maintained)
   - Creation timestamp (automatically set to current time)

## API Endpoints

You can access the reviews through the following REST endpoint:

```
GET /api/quizzes/{quizId}/reviews
```

Example: `GET /api/quizzes/1/reviews` - Returns all reviews for the Java Basics quiz

## How to Use

1. The demo data is generated automatically on application startup
2. The data only populates if the database is empty (to preserve any manually added data)
3. To reset and regenerate the demo data:
   - Delete all records from the database
   - Restart the application

## Files Modified

- `src/main/java/fi/haaga_helia/quizzer/QuizzerBackendApplication.java` - Added review seed data
- `src/test/java/fi/haaga_helia/quizzer/SampleQuizDataTests.java` - Updated tests to include ReviewRepository
