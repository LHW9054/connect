package com.example.connect.repo;

import com.example.connect.domain.Attendance;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AttendanceRepo {
	private final JdbcTemplate jdbc;

	public AttendanceRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	private static final RowMapper<Attendance> MAPPER = (rs, i) -> new Attendance(
			rs.getLong("id"), rs.getLong("member_id"), rs.getString("member_name"), rs.getString("dept"),
			Db.d(rs, "work_date"), Db.dt(rs, "clock_in"), Db.dt(rs, "clock_out"),
			rs.getString("work_type"), rs.getString("note"));

	private static final String SELECT = """
			SELECT a.*, m.name AS member_name, m.dept FROM attendance a JOIN member m ON m.id=a.member_id
			""";

	public Optional<Attendance> find(long memberId, LocalDate date) {
		return jdbc.query(SELECT + " WHERE a.member_id=? AND a.work_date=?", MAPPER, memberId, date)
				.stream().findFirst();
	}

	public List<Attendance> findMonth(long memberId, LocalDate from, LocalDate toExclusive) {
		return jdbc.query(SELECT + " WHERE a.member_id=? AND a.work_date>=? AND a.work_date<? ORDER BY a.work_date",
				MAPPER, memberId, from, toExclusive);
	}

	public List<Attendance> findByDate(LocalDate date) {
		return jdbc.query(SELECT + " WHERE a.work_date=? ORDER BY a.clock_in", MAPPER, date);
	}

	public void clockIn(long memberId, LocalDate date, LocalDateTime at, String type, String note) {
		jdbc.update("""
				INSERT INTO attendance(member_id,work_date,clock_in,work_type,note) VALUES(?,?,?,?,?)
				ON DUPLICATE KEY UPDATE clock_in=COALESCE(clock_in,VALUES(clock_in)),
				work_type=VALUES(work_type), note=VALUES(note)""",
				memberId, date, at, type, note);
	}

	public void clockOut(long memberId, LocalDate date, LocalDateTime at) {
		jdbc.update("UPDATE attendance SET clock_out=? WHERE member_id=? AND work_date=?", at, memberId, date);
	}
}
