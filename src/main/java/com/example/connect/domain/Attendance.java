package com.example.connect.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 1日分の勤怠記録 */
public record Attendance(Long id, Long memberId, String memberName, String dept, LocalDate workDate,
		LocalDateTime clockIn, LocalDateTime clockOut, String workType, String note) {

	/** 勤務時間（分）。退勤前は 0 */
	public long workedMinutes() {
		if (clockIn == null || clockOut == null) return 0;
		return Math.max(0, Duration.between(clockIn, clockOut).toMinutes());
	}

	public String workedText() {
		long m = workedMinutes();
		return m == 0 ? "-" : String.format("%d:%02d", m / 60, m % 60);
	}
}
