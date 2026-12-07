package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.domain.Attendance;
import com.example.connect.domain.Member;
import com.example.connect.repo.AttendanceRepo;
import com.example.connect.repo.MemberRepo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;

/** 勤怠 */
@Controller
@RequestMapping("/attendance")
public class AttendanceController {
	private final AttendanceRepo attendance;
	private final MemberRepo members;

	public AttendanceController(AttendanceRepo attendance, MemberRepo members) {
		this.attendance = attendance;
		this.members = members;
	}

	/** 出勤状況の1行: 社員 + その日の記録（なければ null） */
	public record TeamRow(Member member, Attendance att) {}

	@GetMapping
	public String mine(@RequestParam(required = false) String ym, @AuthenticationPrincipal LoginUser user,
			Model model) {
		YearMonth month;
		try { month = ym == null ? YearMonth.now() : YearMonth.parse(ym); }
		catch (DateTimeParseException e) { month = YearMonth.now(); }

		List<Attendance> rows = attendance.findMonth(user.getMemberId(), month.atDay(1),
				month.plusMonths(1).atDay(1));
		long totalMin = rows.stream().mapToLong(Attendance::workedMinutes).sum();
		long days = rows.stream().filter(a -> a.clockIn() != null).count();

		model.addAttribute("month", month);
		model.addAttribute("prev", month.minusMonths(1));
		model.addAttribute("next", month.plusMonths(1));
		model.addAttribute("rows", rows);
		model.addAttribute("days", days);
		model.addAttribute("totalHours", String.format("%d:%02d", totalMin / 60, totalMin % 60));
		model.addAttribute("avgHours", days == 0 ? "-" :
				String.format("%d:%02d", (totalMin / days) / 60, (totalMin / days) % 60));
		model.addAttribute("myAtt", attendance.find(user.getMemberId(), LocalDate.now()).orElse(null));
		model.addAttribute("workTypes", Options.WORK_TYPES);
		return "attendance/mine";
	}

	@GetMapping("/team")
	public String team(@RequestParam(required = false) String date, Model model) {
		LocalDate d;
		try { d = date == null ? LocalDate.now() : LocalDate.parse(date); }
		catch (DateTimeParseException e) { d = LocalDate.now(); }

		Map<Long, Attendance> byMember = new HashMap<>();
		for (Attendance a : attendance.findByDate(d)) byMember.put(a.memberId(), a);
		List<TeamRow> rows = members.findByStatus("ACTIVE").stream()
				.map(m -> new TeamRow(m, byMember.get(m.id()))).toList();

		model.addAttribute("date", d);
		model.addAttribute("prev", d.minusDays(1));
		model.addAttribute("next", d.plusDays(1));
		model.addAttribute("rows", rows);
		model.addAttribute("inCount", rows.stream().filter(r -> r.att() != null && r.att().clockOut() == null).count());
		model.addAttribute("outCount", rows.stream().filter(r -> r.att() != null && r.att().clockOut() != null).count());
		model.addAttribute("noneCount", rows.stream().filter(r -> r.att() == null).count());
		return "attendance/team";
	}

	@PostMapping("/in")
	public String clockIn(@RequestParam(defaultValue = "OFFICE") String workType,
			@RequestParam(required = false) String note, @RequestParam(defaultValue = "/attendance") String back,
			@AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		attendance.clockIn(user.getMemberId(), LocalDate.now(), LocalDateTime.now().withNano(0),
				Options.pick(workType, Options.WORK_TYPES, "OFFICE"), Options.trim(note, 300));
		ra.addFlashAttribute("toast", "toast.clockIn");
		return "redirect:" + safeBack(back);
	}

	@PostMapping("/out")
	public String clockOut(@RequestParam(defaultValue = "/attendance") String back,
			@AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		attendance.clockOut(user.getMemberId(), LocalDate.now(), LocalDateTime.now().withNano(0));
		ra.addFlashAttribute("toast", "toast.clockOut");
		return "redirect:" + safeBack(back);
	}

	/** 外部サイトへ飛ばないよう、内部パスのみ許可 */
	private static String safeBack(String back) {
		return back.startsWith("/") && !back.startsWith("//") ? back : "/attendance";
	}
}
