package com.example.connect.domain;

import java.time.LocalDateTime;

public record Comment(Long id, Long postId, Long memberId, String memberName, String dept,
		String content, LocalDateTime createdAt) {
}
