package com.example.connect.repo;

import com.example.connect.domain.Visit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class VisitRepo {
	private final JdbcTemplate jdbc;

	public VisitRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	private static final String SELECT = """
			SELECT v.*, s.name AS sales_name, g.name AS ge_name
			FROM visit v
			JOIN member s ON s.id = v.sales_id
			LEFT JOIN member g ON g.id = v.ge_id
			""";

	private static final RowMapper<Visit> MAPPER = (rs, i) -> new Visit(
			rs.getLong("id"), rs.getString("title"), rs.getString("client"), rs.getString("location"),
			Db.dt(rs, "start_at"), Db.dt(rs, "end_at"), rs.getLong("sales_id"), rs.getString("sales_name"),
			Db.l(rs, "ge_id"), rs.getString("ge_name"), rs.getString("purpose"), rs.getString("status"),
			rs.getString("memo"), rs.getLong("created_by"), Db.dt(rs, "created_at"));

	/** [from, to) の間に開始する予定 */
	public List<Visit> findBetween(LocalDateTime from, LocalDateTime to) {
		return jdbc.query(SELECT + " WHERE v.start_at >= ? AND v.start_at < ? ORDER BY v.start_at", MAPPER, from, to);
	}

	public List<Visit> findUpcoming(LocalDateTime from, int limit) {
		return jdbc.query(SELECT + " WHERE v.start_at >= ? AND v.status<>'CANCELLED' ORDER BY v.start_at LIMIT ?",
				MAPPER, from, limit);
	}

	public Optional<Visit> findById(long id) {
		return jdbc.query(SELECT + " WHERE v.id=?", MAPPER, id).stream().findFirst();
	}

	public int countBetween(LocalDateTime from, LocalDateTime to) {
		Integer n = jdbc.queryForObject(
				"SELECT COUNT(*) FROM visit WHERE start_at>=? AND start_at<? AND status<>'CANCELLED'",
				Integer.class, from, to);
		return n == null ? 0 : n;
	}

	public void insert(String title, String client, String location, LocalDateTime start, LocalDateTime end,
			long salesId, Long geId, String purpose, String memo, long createdBy) {
		jdbc.update("""
				INSERT INTO visit(title,client,location,start_at,end_at,sales_id,ge_id,purpose,memo,created_by)
				VALUES(?,?,?,?,?,?,?,?,?,?)""",
				title, client, location, start, end, salesId, geId, purpose, memo, createdBy);
	}

	public void update(long id, String title, String client, String location, LocalDateTime start,
			LocalDateTime end, long salesId, Long geId, String purpose, String status, String memo) {
		jdbc.update("""
				UPDATE visit SET title=?,client=?,location=?,start_at=?,end_at=?,sales_id=?,ge_id=?,
				purpose=?,status=?,memo=? WHERE id=?""",
				title, client, location, start, end, salesId, geId, purpose, status, memo, id);
	}

	public void delete(long id) {
		jdbc.update("DELETE FROM visit WHERE id=?", id);
	}
}
