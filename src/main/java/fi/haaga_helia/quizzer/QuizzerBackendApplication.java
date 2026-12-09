package fi.haaga_helia.quizzer;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import fi.haaga_helia.quizzer.model.AnswerOption;
import fi.haaga_helia.quizzer.model.Category;
import fi.haaga_helia.quizzer.model.Question;
import fi.haaga_helia.quizzer.model.Quiz;
import fi.haaga_helia.quizzer.model.Review;
import fi.haaga_helia.quizzer.repository.AnswerOptionRepository;
import fi.haaga_helia.quizzer.repository.CategoryRepository;
import fi.haaga_helia.quizzer.repository.QuestionRepository;
import fi.haaga_helia.quizzer.repository.QuizRepository;
import fi.haaga_helia.quizzer.repository.ReviewRepository;

@SpringBootApplication
public class QuizzerBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuizzerBackendApplication.class, args);
	}

	@Bean
	public CommandLineRunner generateTestData(QuizRepository quizRepository,
			CategoryRepository categoryRepository, QuestionRepository questionRepository,
			AnswerOptionRepository answerOptionRepository, ReviewRepository reviewRepository) {
		return args -> {
			if (quizRepository.count() == 0) {
				Category programming = getOrCreateCategory(categoryRepository, "Programming", "Programming languages and concepts.");
				Category web = getOrCreateCategory(categoryRepository, "Web Development", "Web technologies.");
				Category databases = getOrCreateCategory(categoryRepository, "Databases", "Database concepts and SQL.");
				Category testing = getOrCreateCategory(categoryRepository, "Software Testing", "Software testing concepts.");
				Category security = getOrCreateCategory(categoryRepository, "Cybersecurity", "Security concepts.");
				List<Quiz> quizzes = quizRepository.saveAll(List.of(
						new Quiz("Java Basics", "Practice Java fundamentals.", "JAVA101", true, null, programming),
						new Quiz("Web Development", "Review HTML, CSS and JavaScript.", "WEB101", true, null, web),
						new Quiz("Database Basics", "Test your knowledge of SQL.", "DB101", true, null, databases),
						new Quiz("Software Testing", "Explore software testing fundamentals.", "TEST101", true, null, testing),
						new Quiz("Cybersecurity Basics", "Review common security concepts.", "SEC101", true, null, security)));

				seedQuestions(quizzes, questionRepository, answerOptionRepository);
				seedReviews(quizzes, reviewRepository);
			}
		};
	}

	private void seedQuestions(List<Quiz> quizzes, QuestionRepository questionRepository,
			AnswerOptionRepository answerOptionRepository) {
		List<Question> questions = new ArrayList<>();
		List<AnswerOption> answerOptions = new ArrayList<>();

		addQuestion(questions, answerOptions, quizzes.get(0), "Which keyword creates a subclass in Java?", 1,
				"implements", "extends", "inherits", "super");
		addQuestion(questions, answerOptions, quizzes.get(0), "Which type stores true or false values?", 2,
				"int", "String", "boolean", "char");
		addQuestion(questions, answerOptions, quizzes.get(0), "What is the entry point of a standard Java application?", 0,
				"public static void main(String[] args)", "public void start(String[] args)",
				"static int run(String[] args)", "private main()");

		addQuestion(questions, answerOptions, quizzes.get(1), "Which HTML element creates a hyperlink?", 1,
				"<link>", "<a>", "<href>", "<url>");
		addQuestion(questions, answerOptions, quizzes.get(1), "Which CSS property changes the text color?", 2,
				"font-style", "background-color", "color", "text-decoration");
		addQuestion(questions, answerOptions, quizzes.get(1), "Which keyword declares a block-scoped variable in JavaScript?", 0,
				"let", "var", "static", "define");

		addQuestion(questions, answerOptions, quizzes.get(2), "Which SQL statement retrieves rows from a table?", 3,
				"UPDATE", "INSERT", "ALTER", "SELECT");
		addQuestion(questions, answerOptions, quizzes.get(2), "Which clause filters rows before grouping?", 0,
				"WHERE", "HAVING", "ORDER BY", "GROUP BY");
		addQuestion(questions, answerOptions, quizzes.get(2), "Which constraint uniquely identifies each row in a table?", 2,
				"FOREIGN KEY", "NOT NULL", "PRIMARY KEY", "DEFAULT");

		addQuestion(questions, answerOptions, quizzes.get(3), "What is the main purpose of a unit test?", 1,
				"Measure production performance", "Check a small unit of code in isolation",
				"Replace all integration tests", "Deploy the application");
		addQuestion(questions, answerOptions, quizzes.get(3), "What does a regression test check for?", 3,
				"Whether a feature has a user guide", "Whether code follows formatting rules",
				"Whether the database is backed up", "Whether a change broke existing behavior");
		addQuestion(questions, answerOptions, quizzes.get(3), "Which testing technique checks behavior without inspecting internal code?", 0,
				"Black-box testing", "White-box testing", "Static analysis", "Code review");

		addQuestion(questions, answerOptions, quizzes.get(4), "What is the purpose of multi-factor authentication?", 2,
				"To reuse one password across services", "To encrypt stored files automatically",
				"To require more than one proof of identity", "To make accounts publicly accessible");
		addQuestion(questions, answerOptions, quizzes.get(4), "Which is the strongest password practice?", 1,
				"Use a short password that is easy to remember",
				"Use a unique, long password for each account",
				"Reuse a password with a different username", "Write passwords in a public document");
		addQuestion(questions, answerOptions, quizzes.get(4), "What does HTTPS help protect in transit?", 0,
				"Communication between a browser and a website",
				"The physical security of the server", "The accuracy of website content",
				"Files already stored on a user's device");

		questionRepository.saveAll(questions);
		answerOptionRepository.saveAll(answerOptions);
	}

	private void addQuestion(List<Question> questions, List<AnswerOption> answerOptions, Quiz quiz,
			String questionText, int correctIndex, String... optionTexts) {
		Question question = new Question();
		question.setQuestionText(questionText);
		question.setQuiz(quiz);
		questions.add(question);

		for (int i = 0; i < optionTexts.length; i++) {
			AnswerOption option = new AnswerOption();
			option.setOptionText(optionTexts[i]);
			option.setCorrect(i == correctIndex);
			option.setQuestion(question);
			answerOptions.add(option);
		}
	}

	private Category getOrCreateCategory(CategoryRepository repository, String name, String description) {
		List<Category> existing = repository.findByName(name);
		if (!existing.isEmpty()) {
			return existing.get(0);
		}
		return repository.save(new Category(name, description));
	}

	private void seedReviews(List<Quiz> quizzes, ReviewRepository reviewRepository) {
		List<Review> reviews = new ArrayList<>();

		// Reviews for Java Basics Quiz
		reviews.add(new Review("Alice Johnson", 5, "Excellent quiz! Great for learning Java fundamentals. Clear questions and good difficulty progression.", quizzes.get(0)));
		reviews.add(new Review("Bob Smith", 4, "Very useful quiz. I learned a lot about inheritance and polymorphism. Some questions could be more challenging.", quizzes.get(0)));
		reviews.add(new Review("Carol Davis", 5, "Perfect for beginners! The main method question was particularly helpful. Would recommend.", quizzes.get(0)));
		reviews.add(new Review("David Wilson", 3, "Good content but some questions were confusing. The explanations could be clearer.", quizzes.get(0)));
		reviews.add(new Review("Emma Brown", 4, "Solid quiz for Java learners. Covers important concepts well.", quizzes.get(0)));

		// Reviews for Web Development Quiz
		reviews.add(new Review("Frank Miller", 4, "Great introduction to web technologies. HTML and CSS questions were spot on.", quizzes.get(1)));
		reviews.add(new Review("Grace Lee", 5, "Fantastic quiz! JavaScript section was particularly well-designed. Very engaging.", quizzes.get(1)));
		reviews.add(new Review("Henry Clark", 4, "Good variety of questions. Would be better with some CSS flexbox and grid questions.", quizzes.get(1)));
		reviews.add(new Review("Iris Martinez", 5, "Perfect for anyone starting web development. Highly recommend this quiz!", quizzes.get(1)));
		reviews.add(new Review("Jack Thompson", 3, "Decent quiz but needs more modern JavaScript questions like async/await.", quizzes.get(1)));

		// Reviews for Database Basics Quiz
		reviews.add(new Review("Karen White", 5, "Excellent SQL quiz! All fundamental concepts are covered. This helped me prepare for my exam.", quizzes.get(2)));
		reviews.add(new Review("Leo Garcia", 4, "Good basic SQL knowledge test. Would love to see more complex JOIN scenarios.", quizzes.get(2)));
		reviews.add(new Review("Maya Patel", 5, "Very comprehensive and well-structured. The PRIMARY KEY question was crucial.", quizzes.get(2)));
		reviews.add(new Review("Nathan Roberts", 4, "Solid quiz for database fundamentals. Clear and concise questions.", quizzes.get(2)));
		reviews.add(new Review("Olivia Taylor", 3, "Basic but good. Needed more variety in question types.", quizzes.get(2)));

		// Reviews for Software Testing Quiz
		reviews.add(new Review("Paul Anderson", 5, "Outstanding quiz on testing methodologies! Really helped me understand the differences between test types.", quizzes.get(3)));
		reviews.add(new Review("Quinn Harris", 4, "Very informative. The black-box vs white-box question was enlightening.", quizzes.get(3)));
		reviews.add(new Review("Rachel Young", 5, "Excellent coverage of testing concepts. Perfect for QA professionals.", quizzes.get(3)));
		reviews.add(new Review("Steven Hall", 4, "Good quiz but could include questions about test automation tools.", quizzes.get(3)));
		reviews.add(new Review("Tina Moore", 3, "Decent introduction to testing. Wish there were more practical examples.", quizzes.get(3)));

		// Reviews for Cybersecurity Basics Quiz
		reviews.add(new Review("Uma Sharma", 5, "Absolutely essential information for everyone! The MFA question was particularly important.", quizzes.get(4)));
		reviews.add(new Review("Victor Chang", 4, "Great quiz on security basics. Covered password security well.", quizzes.get(4)));
		reviews.add(new Review("Wendy Foster", 5, "Fantastic resource for understanding cybersecurity. HTTPS explanation was clear and helpful.", quizzes.get(4)));
		reviews.add(new Review("Xavier Lopez", 4, "Solid security overview. Would benefit from questions about phishing and social engineering.", quizzes.get(4)));
		reviews.add(new Review("Yara Ahmed", 3, "Basic security concepts are covered but could be more in-depth.", quizzes.get(4)));

		reviewRepository.saveAll(reviews);
	}

}

