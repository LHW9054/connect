package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.repo.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@Controller
public class DashboardController {
	private final MemberRepo members;
	private final VisitRepo visits;
	private final AttendanceRepo attendance;
	private final StudyRepo study;
	private final BoardRepo board;

	public DashboardController(MemberRepo members, VisitRepo visits, AttendanceRepo attendance,
			StudyRepo study, BoardRepo board) {
		this.members = members;
		this.visits = visits;
		this.attendance = attendance;
		this.study = study;
		this.board = board;
	}

	@GetMapping("/")
	public String home(@AuthenticationPrincipal LoginUser user, Model model) {
		LocalDate today = LocalDate.now();
		LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate month1 = today.withDayOfMonth(1);

		model.addAttribute("today", today);
		model.addAttribute("now", LocalDateTime.now());
		model.addAttribute("todayVisits", visits.findBetween(today.atStartOfDay(), today.plusDays(1).atStartOfDay()));
		model.addAttribute("upcoming", visits.findUpcoming(today.plusDays(1).atStartOfDay(), 5));
		model.addAttribute("myAtt", attendance.find(user.getMemberId(), today).orElse(null));
		model.addAttribute("teamAtt", attendance.findByDate(today));
		model.addAttribute("activeCount", members.countActive());
		model.addAttribute("weekVisitCount",
				visits.countBetween(monday.atStartOfDay(), monday.plusDays(7).atStartOfDay()));
		model.addAttribute("myStudyMinutes", study.sumMinutes(user.getMemberId(), month1, month1.plusMonths(1)));
		model.addAttribute("ranking", study.ranking(month1, month1.plusMonths(1)).stream().limit(5).toList());
		model.addAttribute("recentPosts", board.recent(5));
		model.addAttribute("recentStudy", study.search(null, null, 4));
		model.addAttribute("workTypes", Options.WORK_TYPES);
		return "dashboard";
	}
}
