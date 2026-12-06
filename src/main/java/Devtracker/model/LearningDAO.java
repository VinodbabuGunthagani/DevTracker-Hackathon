
package Devtracker.model;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LearningDAO {

	private final JdbcTemplate jdbcTemplate;

	public LearningDAO(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public String getCachedLesson(String cacheKey) {

		String sql = """
				SELECT lesson_json
				FROM learning_lessons
				WHERE cache_key = ?
				""";

		List<String> results = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("lesson_json"), cacheKey);

		return results.isEmpty() ? null : results.get(0);
	}

	public void saveLesson(String cacheKey, String subject, String topic, String subtopic, String currentLevel,
			String lessonJson) {

		String sql = """
				INSERT INTO learning_lessons
				(cache_key, subject, topic, subtopic, current_level, lesson_json)
				VALUES (?, ?, ?, ?, ?, ?)
				""";

		jdbcTemplate.update(sql, cacheKey, subject, topic, subtopic, currentLevel, lessonJson);
	}
}
