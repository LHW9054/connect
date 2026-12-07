package com.example.connect.web;

import java.util.List;

/** 選択肢一覧（表示名は messages*.properties の同名キー） */
public final class Options {
	private Options() {}

	public static final List<String> DEPTS = List.of("MANAGER", "SALES", "GE");
	public static final List<String> VISIT_PURPOSES = List.of("MEETING", "DEMO", "SUPPORT", "INSTALL", "OTHER");
	public static final List<String> VISIT_STATUSES = List.of("PLANNED", "DONE", "CANCELLED");
	public static final List<String> WORK_TYPES = List.of("OFFICE", "VISIT", "REMOTE");
	public static final List<String> STUDY_CATEGORIES = List.of("PRODUCT", "TECH", "LANGUAGE", "SALES", "CERT", "OTHER");
	public static final List<String> POST_CATEGORIES = List.of("NOTICE", "IDEA", "QUESTION", "FREE");

	static String pick(String v, List<String> allowed, String fallback) {
		return v != null && allowed.contains(v) ? v : fallback;
	}

	static String trim(String s, int max) {
		if (s == null) return null;
		s = s.strip();
		if (s.isEmpty()) return null;
		return s.length() > max ? s.substring(0, max) : s;
	}
}
