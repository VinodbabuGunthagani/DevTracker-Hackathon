
package Devtracker.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RoadmapDAO {

	private final JdbcTemplate jdbcTemplate;

	public RoadmapDAO(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<Map<String, Object>> getAllRoadmaps() {

		String sql = """
				SELECT id, title, description, duration, created_at
				FROM roadmaps
				ORDER BY created_at DESC
				""";

		return jdbcTemplate.queryForList(sql);
	}

	public Long saveRoadmap(String title, String description, String duration, String roadmapJson) {

		String sql = """
				INSERT INTO roadmaps
				(title, description, duration, roadmap_json)
				VALUES (?, ?, ?, ?)
				""";

		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update(connection -> {
			PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

			statement.setString(1, title);
			statement.setString(2, description);
			statement.setString(3, duration);
			statement.setString(4, roadmapJson);

			return statement;
		}, keyHolder);

		return keyHolder.getKey().longValue();
	}

	public Map<String, Object> getRoadmapById(Long id) {

		String sql = """
				SELECT id, title, description, duration, roadmap_json
				FROM roadmaps
				WHERE id = ?
				""";

		List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, id);

		if (results.isEmpty()) {
			return null;
		}

		return results.get(0);
	}
}
