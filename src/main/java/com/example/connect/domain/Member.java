package com.example.connect.domain;

import java.time.LocalDateTime;

/** 社員。dept = MANAGER(上長) / SALES(営業) / GE(グローバルエンジニア) */
public record Member(Long id, String loginId, String passwordHash, String name, String nameKana,
		String dept, String position, String email, String phone, String role, String status,
		LocalDateTime createdAt, LocalDateTime approvedAt) {

	public boolean isAdmin() { return "ADMIN".equals(role); }
	public boolean isActive() { return "ACTIVE".equals(status); }
	/** 氏名の1文字目（アバター表示用） */
	public String initial() { return name == null || name.isEmpty() ? "?" : name.substring(0, 1); }
}
