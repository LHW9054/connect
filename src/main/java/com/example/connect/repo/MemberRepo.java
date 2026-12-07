package com.example.connect.repo;

import com.example.connect.domain.Member;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MemberRepo {
	private final JdbcTemplate jdbc;

	public MemberRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	static final RowMapper<Member> MAPPER = (rs, i) -> new Member(
			rs.getLong("id"), rs.getString("login_id"), rs.getString("password_hash"),
			rs.getString("name"), rs.getString("name_kana"), rs.getString("dept"),
			rs.getString("position"), rs.getString("email"), rs.getString("phone"),
			rs.getString("role"), rs.getString("status"),
			Db.dt(rs, "created_at"), Db.dt(rs, "approved_at"));

	private static final String ORDER =
			" ORDER BY FIELD(dept,'MANAGER','SALES','GE'), name";

	public Optional<Member> findByLoginId(String loginId) {
		return jdbc.query("SELECT * FROM member WHERE login_id=?", MAPPER, loginId).stream().findFirst();
	}

	public Optional<Member> findById(long id) {
		return jdbc.query("SELECT * FROM member WHERE id=?", MAPPER, id).stream().findFirst();
	}

	public boolean existsLoginId(String loginId) {
		Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE login_id=?", Integer.class, loginId);
		return n != null && n > 0;
	}

	public List<Member> findByStatus(String status) {
		return jdbc.query("SELECT * FROM member WHERE status=?" + ORDER, MAPPER, status);
	}

	public List<Member> findActiveByDept(String dept) {
		return jdbc.query("SELECT * FROM member WHERE status='ACTIVE' AND dept=? ORDER BY name", MAPPER, dept);
	}

	public List<Member> findAll() {
		return jdbc.query("SELECT * FROM member" + ORDER, MAPPER);
	}

	public int countActive() {
		Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE status='ACTIVE'", Integer.class);
		return n == null ? 0 : n;
	}

	public int countPending() {
		Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE status='PENDING'", Integer.class);
		return n == null ? 0 : n;
	}

	public void insert(String loginId, String hash, String name, String kana, String dept, String position,
			String email, String phone, String role, String status) {
		jdbc.update("""
				INSERT INTO member(login_id,password_hash,name,name_kana,dept,position,email,phone,role,status,approved_at)
				VALUES(?,?,?,?,?,?,?,?,?,?, IF(?='ACTIVE',NOW(),NULL))""",
				loginId, hash, name, kana, dept, position, email, phone, role, status, status);
	}

	public void updateStatus(long id, String status) {
		jdbc.update("UPDATE member SET status=?, approved_at=IF(?='ACTIVE',NOW(),approved_at) WHERE id=?",
				status, status, id);
	}

	public void updateRole(long id, String role) {
		jdbc.update("UPDATE member SET role=? WHERE id=?", role, id);
	}

	public void updateDept(long id, String dept, String position) {
		jdbc.update("UPDATE member SET dept=?, position=? WHERE id=?", dept, position, id);
	}

	public void updatePassword(long id, String hash) {
		jdbc.update("UPDATE member SET password_hash=? WHERE id=?", hash, id);
	}
}
