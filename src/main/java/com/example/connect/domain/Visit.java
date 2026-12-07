package com.example.connect.domain;

import java.time.LocalDateTime;

/** 営業訪問予定。営業担当 + 同行GE */
public record Visit(Long id, String title, String client, String location,
		LocalDateTime startAt, LocalDateTime endAt, Long salesId, String salesName,
		Long geId, String geName, String purpose, String status, String memo,
		Long createdBy, LocalDateTime createdAt) {
}
