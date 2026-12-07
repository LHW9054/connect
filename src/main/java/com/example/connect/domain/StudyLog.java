package com.example.connect.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudyLog(Long id, Long memberId, String memberName, String dept, LocalDate studyDate,
		String category, String title, int minutes, String content, LocalDateTime createdAt) {
}
