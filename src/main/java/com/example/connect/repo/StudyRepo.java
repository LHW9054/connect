package com.example.connect.repo;

import com.example.connect.domain.StudyLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class StudyRepo {
	private final JdbcTemplate jdbc;

	public StudyRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	private static final RowMapper<StudyLog> MAPPER = (rs, i) -> new StudyLog(
			rs.getLong("id"), rs.getLong("member_id"), rs.getString("member_name"), rs.getString("dept"),
			Db.d(rs, "study_date"), rs.getString("category"), rs.getString("title"), rs.getInt("minutes"),
			rs.getString("content"), Db.dt(rs, "created_at"));

	private static final String SELECT = """
			SELECT s.*, m.name AS member_name, m.dept FROM study_log s JOIN member m ON m.id=s.member_id
			""";

	public List<StudyLog> search(Long memberId, String category, int limit) {
		StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
		List<Object> args = new ArrayList<>();
		if (memberId != null) { sql.append(" AND s.member_id=?"); args.add(memberId); }
		if (category != null && !category.isBlank()) { sql.append(" AND s.category=?"); args.add(category); }
		sql.append(" ORDER BY s.study_date DESC, s.id DESC LIMIT ?");
		args.add(limit);
		return jdbc.query(sql.toString(), MAPPER, args.toArray());
	}

	public Optional<StudyLog> findById(long id) {
		return jdbc.query(SELECT + " WHERE s.id=?", MAPPER, id).stream().findFirst();
	}

	/** 期間内の社員別学習時間ランキング */
	public List<Map<String, Object>> ranking(LocalDate from, LocalDate toExclusive) {
		return jdbc.queryForList("""
				SELECT m.id, m.name, m.dept, SUM(s.minutes) AS total, COUNT(*) AS cnt
				FROM study_log s JOIN member m ON m.id=s.member_id
				WHERE s.study_date>=? AND s.study_date<?
				GROUP BY m.id, m.name, m.dept ORDER BY total DESC LIMIT 10""", from, toExclusive);
	}

	public int sumMinutes(long memberId, LocalDate from, LocalDate toExclusive) {
		Integer n = jdbc.queryForObject(
				"SELECT COALESCE(SUM(minutes),0) FROM study_log WHERE member_id=? AND study_date>=? AND study_date<?",
				Integer.class, memberId, from, toExclusive);
		return n == null ? 0 : n;
	}

	public void insert(long memberId, LocalDate date, String category, String title, int minutes, String content) {
		jdbc.update("INSERT INTO study_log(member_id,study_date,category,title,minutes,content) VALUES(?,?,?,?,?,?)",
				memberId, date, category, title, minutes, content);
	}

	public void delete(long id) {
		jdbc.update("DELETE FROM study_log WHERE id=?", id);
	}
}
