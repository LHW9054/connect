package com.example.connect.repo;

import com.example.connect.domain.Comment;
import com.example.connect.domain.Post;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class BoardRepo {
	private final JdbcTemplate jdbc;

	public BoardRepo(JdbcTemplate jdbc) { this.jdbc = jdbc; }

	private static final String SELECT = """
			SELECT p.*, m.name AS member_name, m.dept,
			  (SELECT COUNT(*) FROM post_comment c WHERE c.post_id=p.id) AS comment_count
			FROM post p JOIN member m ON m.id=p.member_id
			""";

	private static final RowMapper<Post> MAPPER = (rs, i) -> new Post(
			rs.getLong("id"), rs.getLong("member_id"), rs.getString("member_name"), rs.getString("dept"),
			rs.getString("category"), rs.getString("title"), rs.getString("content"), rs.getInt("views"),
			rs.getInt("comment_count"), Db.dt(rs, "created_at"));

	private static final RowMapper<Comment> C_MAPPER = (rs, i) -> new Comment(
			rs.getLong("id"), rs.getLong("post_id"), rs.getLong("member_id"), rs.getString("member_name"),
			rs.getString("dept"), rs.getString("content"), Db.dt(rs, "created_at"));

	public List<Post> list(String category, String q, int limit) {
		StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
		List<Object> args = new ArrayList<>();
		if (category != null && !category.isBlank()) { sql.append(" AND p.category=?"); args.add(category); }
		if (q != null && !q.isBlank()) {
			sql.append(" AND (p.title LIKE ? OR p.content LIKE ?)");
			args.add("%" + q + "%");
			args.add("%" + q + "%");
		}
		// お知らせは常に上に表示
		sql.append(" ORDER BY (p.category='NOTICE') DESC, p.id DESC LIMIT ?");
		args.add(limit);
		return jdbc.query(sql.toString(), MAPPER, args.toArray());
	}

	public List<Post> recent(int limit) {
		return jdbc.query(SELECT + " ORDER BY p.id DESC LIMIT ?", MAPPER, limit);
	}

	public Optional<Post> findById(long id) {
		return jdbc.query(SELECT + " WHERE p.id=?", MAPPER, id).stream().findFirst();
	}

	public void incViews(long id) {
		jdbc.update("UPDATE post SET views=views+1 WHERE id=?", id);
	}

	public long insert(long memberId, String category, String title, String content) {
		jdbc.update("INSERT INTO post(member_id,category,title,content) VALUES(?,?,?,?)",
				memberId, category, title, content);
		Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
		return id == null ? 0 : id;
	}

	public void delete(long id) {
		jdbc.update("DELETE FROM post_comment WHERE post_id=?", id);
		jdbc.update("DELETE FROM post WHERE id=?", id);
	}

	public List<Comment> comments(long postId) {
		return jdbc.query("""
				SELECT c.*, m.name AS member_name, m.dept FROM post_comment c JOIN member m ON m.id=c.member_id
				WHERE c.post_id=? ORDER BY c.id""", C_MAPPER, postId);
	}

	public Optional<Comment> findComment(long id) {
		return jdbc.query("""
				SELECT c.*, m.name AS member_name, m.dept FROM post_comment c JOIN member m ON m.id=c.member_id
				WHERE c.id=?""", C_MAPPER, id).stream().findFirst();
	}

	public void insertComment(long postId, long memberId, String content) {
		jdbc.update("INSERT INTO post_comment(post_id,member_id,content) VALUES(?,?,?)", postId, memberId, content);
	}

	public void deleteComment(long id) {
		jdbc.update("DELETE FROM post_comment WHERE id=?", id);
	}
}
