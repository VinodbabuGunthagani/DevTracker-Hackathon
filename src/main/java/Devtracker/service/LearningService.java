
package Devtracker.service;

import org.springframework.stereotype.Service;

import Devtracker.model.LearningDAO;
import Devtracker.dto.LearningRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class LearningService {

	private final GeminiService geminiService;
	private final LearningDAO learningDAO;

	public String getCachedLesson(LearningRequest request) {

		String cacheKey = generateCacheKey(request.getSubject(), request.getTopic(), request.getSubtopic(),
				request.getCurrentLevel());

		return learningDAO.getCachedLesson(cacheKey);
	}

	public LearningService(GeminiService geminiService, LearningDAO learningDAO) {

		this.geminiService = geminiService;
		this.learningDAO = learningDAO;
	}

	public String generateLesson(LearningRequest request) {

		// 1. Generate unique cache key for HTML lessons
		String cacheKey = generateCacheKey(request.getSubject(), request.getTopic(), request.getSubtopic(),
				request.getCurrentLevel());

		// 2. Check database cache
		String cachedLesson = learningDAO.getCachedLesson(cacheKey);

		if (cachedLesson != null) {
			System.out.println("HTML lesson loaded from database cache.");
			return cachedLesson;
		}

		// 3. Generate HTML lesson using Gemini
		String prompt = """
				You are an expert programming instructor and educational
				textbook author.

				Create a detailed, high-quality lesson for the following:

				Subject: %s
				Topic: %s
				Subtopic: %s
				Student Level: %s

				OUTPUT REQUIREMENTS:

				Return ONLY an HTML fragment.
				Do not return JSON.
				Do not use Markdown code fences.
				Do not include html, head or body tags.
				Do not include JavaScript or external CSS.

				Use semantic HTML elements such as:
				h1, h2, h3, p, ul, ol, li, pre, code,
				table, blockquote, section and article.

				LESSON STRUCTURE:

				1. Lesson introduction
				2. Learning objectives
				3. Detailed concept explanation
				4. Important terminology
				5. Step-by-step explanations
				6. Practical programming examples
				7. Code examples with explanations
				8. Common mistakes and how to avoid them
				9. At least 5 important key points
				10. Practical exercises
				11. Five multiple-choice quiz questions
				12. Correct answers with explanations
				13. Lesson summary

				CONTENT REQUIREMENTS:

				- Explain concepts according to the student's level.
				- Avoid shallow or generic explanations.
				- Include realistic examples.
				- Explain code line by line where appropriate.
				- Use tables when they improve understanding.
				- Keep code inside pre and code elements.
				- Make the content suitable for a professional study book.
				- Ensure all HTML tags are properly closed.
				- Do not invent technical facts.

				Return only the HTML fragment.
				""".formatted(request.getSubject(), request.getTopic(), request.getSubtopic(),
				request.getCurrentLevel());

		String generatedContent = geminiService.generateHtmlContent(prompt);

		if (generatedContent == null || generatedContent.isBlank()) {
			throw new RuntimeException("Gemini generated an empty lesson.");
		}

		// 4. Wrap generated content in a complete HTML page
		String htmlLesson = buildLessonPage(request, generatedContent);

		// 5. Save HTML in existing LONGTEXT column
		learningDAO.saveLesson(cacheKey, request.getSubject(), request.getTopic(), request.getSubtopic(),
				request.getCurrentLevel(), htmlLesson);

		System.out.println("New HTML lesson generated and saved.");

		return htmlLesson;
	}

	// Build complete standalone HTML document

	private String buildLessonPage(LearningRequest request, String content) {

		String html = """
				<!DOCTYPE html>
				<html lang="en">
				<head>
				    <meta charset="UTF-8">
				    <meta name="viewport" content="width=device-width, initial-scale=1.0">
				    <title>@@TITLE@@</title>

				    <style>
				        * {
				            box-sizing: border-box;
				        }

				        body {
				            margin: 0;
				            background: #0f172a;
				            color: #e2e8f0;
				            font-family: Arial, sans-serif;
				            line-height: 1.8;
				        }

				        .lesson-container {
				            max-width: 950px;
				            margin: 40px auto;
				            padding: 35px;
				            background: #1e293b;
				            border-radius: 14px;
				        }

				        h1, h2, h3 {
				            color: #93c5fd;
				            line-height: 1.4;
				        }

				        h1 {
				            font-size: 32px;
				        }

				        h2 {
				            margin-top: 35px;
				            border-bottom: 1px solid #334155;
				            padding-bottom: 8px;
				        }

				        p, li {
				            color: #cbd5e1;
				        }

				        pre {
				            background: #020617;
				            padding: 20px;
				            border-radius: 10px;
				            overflow-x: auto;
				        }

				        code {
				            color: #86efac;
				            font-family: Consolas, monospace;
				        }

				        table {
				            width: 100%;
				            border-collapse: collapse;
				            margin: 20px 0;
				        }

				        th, td {
				            padding: 12px;
				            border: 1px solid #475569;
				            text-align: left;
				        }

				        blockquote {
				            border-left: 4px solid #60a5fa;
				            padding-left: 18px;
				            color: #94a3b8;
				        }

				        @media(max-width: 600px) {
				            .lesson-container {
				                margin: 10px;
				                padding: 20px;
				            }
				        }

				        @media print {
				            body {
				                background: white;
				                color: black;
				            }

				            .lesson-container {
				                background: white;
				                color: black;
				                margin: 0;
				            }

				            h1, h2, h3, p, li {
				                color: black;
				            }

				            pre {
				                background: #f1f5f9;
				            }
				        }
				    </style>
				</head>

				<body>
				    <main class="lesson-container">
				        <h1>@@TITLE@@</h1>

				        <p><strong>Subject:</strong> @@SUBJECT@@</p>
				        <p><strong>Topic:</strong> @@TOPIC@@</p>
				        <p><strong>Level:</strong> @@LEVEL@@</p>

				        <hr>

				        @@CONTENT@@
				    </main>
				</body>
				</html>
				""";

		return html.replace("@@TITLE@@", escapeHtml(request.getSubtopic()))
				.replace("@@SUBJECT@@", escapeHtml(request.getSubject()))
				.replace("@@TOPIC@@", escapeHtml(request.getTopic()))
				.replace("@@LEVEL@@", escapeHtml(request.getCurrentLevel())).replace("@@CONTENT@@", content);
	}

	private String escapeHtml(String value) {
		if (value == null)
			return "";

		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#39;");
	}

	// Generate SHA-256 cache key
	private String generateCacheKey(String subject, String topic, String subtopic, String currentLevel) {

		String input = String.join("|", "HTML-LESSON-V1", subject.trim(), topic.trim(), subtopic.trim(),
				currentLevel.trim());

		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

			StringBuilder result = new StringBuilder();

			for (byte b : hash) {
				result.append(String.format("%02x", b));
			}

			return result.toString();

		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Unable to generate cache key", e);
		}
	}
}
