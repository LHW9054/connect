package com.example.connect.domain;

import java.time.LocalDateTime;

public record Post(Long id, Long memberId, String memberName, String dept, String category,
		String title, String content, int views, int commentCount, LocalDateTime createdAt) {

	public boolean isNew() { return createdAt != null && createdAt.isAfter(LocalDateTime.now().minusDays(2)); }
}
