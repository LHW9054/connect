package com.example.connect.repo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** ResultSet から日付を取り出すヘルパー */
final class Db {
	private Db() {}

	static LocalDateTime dt(ResultSet rs, String col) throws SQLException {
		Timestamp t = rs.getTimestamp(col);
		return t == null ? null : t.toLocalDateTime();
	}

	static LocalDate d(ResultSet rs, String col) throws SQLException {
		java.sql.Date v = rs.getDate(col);
		return v == null ? null : v.toLocalDate();
	}

	static Long l(ResultSet rs, String col) throws SQLException {
		long v = rs.getLong(col);
		return rs.wasNull() ? null : v;
	}
}
