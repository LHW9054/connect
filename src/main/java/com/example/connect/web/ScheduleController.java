package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.domain.Member;
import com.example.connect.domain.Visit;
import com.example.connect.repo.MemberRepo;
import com.example.connect.repo.VisitRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

/** 営業訪問スケジュール（営業 + 同行GE）— 月カレンダー + 一覧 */
@Controller
@RequestMapping("/schedule")
public class ScheduleController {
	private final VisitRepo visits;
	private final MemberRepo members;

	public ScheduleController(VisitRepo visits, MemberRepo members) {
		this.visits = visits;
		this.members = members;
	}

	/** カレンダーの1マス */
	public record Day(LocalDate date, boolean inMonth, boolean today, List<Visit> visits) {
		public boolean weekend() { return date.getDayOfWeek().getValue() >= 6; }
	}

	@GetMapping
	public String calendar(@RequestParam(required = false) String ym, Model model) {
		YearMonth month;
		try { month = ym == null ? YearMonth.now() : YearMonth.parse(ym); }
		catch (DateTimeParseException e) { month = YearMonth.now(); }

		LocalDate first = month.atDay(1);
		LocalDate gridStart = first.minusDays(first.getDayOfWeek().getValue() % 7); // 日曜始まり
		LocalDate gridEnd = gridStart.plusWeeks(6);
		List<Visit> all = visits.findBetween(gridStart.atStartOfDay(), gridEnd.atStartOfDay());

		Map<LocalDate, List<Visit>> byDay = new HashMap<>();
		for (Visit v : all) byDay.computeIfAbsent(v.startAt().toLocalDate(), k -> new ArrayList<>()).add(v);

		LocalDate today = LocalDate.now();
		List<List<Day>> weeks = new ArrayList<>();
		for (int w = 0; w < 6; w++) {
			List<Day> week = new ArrayList<>();
			for (int d = 0; d < 7; d++) {
				LocalDate date = gridStart.plusDays(w * 7L + d);
				week.add(new Day(date, YearMonth.from(date).equals(month), date.equals(today),
						byDay.getOrDefault(date, List.of())));
			}
			// 最終行がすべて翌月なら省略
			if (w >= 4 && !week.get(0).inMonth()) break;
			weeks.add(week);
		}

		YearMonth m = month;
		model.addAttribute("month", month);
		model.addAttribute("prev", month.minusMonths(1));
		model.addAttribute("next", month.plusMonths(1));
		model.addAttribute("weeks", weeks);
		model.addAttribute("monthVisits", all.stream()
				.filter(v -> YearMonth.from(v.startAt()).equals(m)).toList());
		return "schedule/calendar";
	}

	@GetMapping("/new")
	public String newForm(@RequestParam(required = false) String date, @AuthenticationPrincipal LoginUser user,
			Model model) {
		Map<String, Object> f = new HashMap<>();
		f.put("date", date != null ? date : LocalDate.now().toString());
		f.put("startTime", "10:00");
		f.put("endTime", "12:00");
		f.put("purpose", "MEETING");
		f.put("status", "PLANNED");
		f.put("salesId", user.getMemberId());
		formOptions(model);
		model.addAttribute("f", f);
		return "schedule/form";
	}

	@PostMapping
	public String create(@RequestParam Map<String, String> f, @AuthenticationPrincipal LoginUser user,
			Model model, RedirectAttributes ra) {
		Parsed p = parse(f);
		if (p == null) return invalid(f, model);
		visits.insert(p.title, p.client, p.location, p.start, p.end, p.salesId, p.geId, p.purpose, p.memo,
				user.getMemberId());
		ra.addFlashAttribute("toast", "toast.saved");
		return "redirect:/schedule?ym=" + YearMonth.from(p.start);
	}

	@GetMapping("/{id}")
	public String detail(@PathVariable long id, Model model) {
		model.addAttribute("v", find(id));
		return "schedule/detail";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable long id, Model model) {
		Visit v = find(id);
		Map<String, Object> f = new HashMap<>();
		f.put("id", v.id());
		f.put("title", v.title());
		f.put("client", v.client());
		f.put("location", v.location());
		f.put("date", v.startAt().toLocalDate().toString());
		f.put("startTime", v.startAt().toLocalTime().toString());
		f.put("endTime", v.endAt().toLocalTime().toString());
		f.put("salesId", v.salesId());
		f.put("geId", v.geId());
		f.put("purpose", v.purpose());
		f.put("status", v.status());
		f.put("memo", v.memo());
		formOptions(model);
		model.addAttribute("f", f);
		return "schedule/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable long id, @RequestParam Map<String, String> f, Model model,
			RedirectAttributes ra) {
		find(id);
		Parsed p = parse(f);
		if (p == null) {
			f.put("id", String.valueOf(id));
			return invalid(f, model);
		}
		visits.update(id, p.title, p.client, p.location, p.start, p.end, p.salesId, p.geId, p.purpose,
				Options.pick(f.get("status"), Options.VISIT_STATUSES, "PLANNED"), p.memo);
		ra.addFlashAttribute("toast", "toast.saved");
		return "redirect:/schedule/" + id;
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable long id, @AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		Visit v = find(id);
		Auth.requireOwnerOrAdmin(user, v.createdBy());
		visits.delete(id);
		ra.addFlashAttribute("toast", "toast.deleted");
		return "redirect:/schedule?ym=" + YearMonth.from(v.startAt());
	}

	// ---- 内部ヘルパー ----

	private record Parsed(String title, String client, String location, LocalDateTime start, LocalDateTime end,
			long salesId, Long geId, String purpose, String memo) {}

	private Parsed parse(Map<String, String> f) {
		try {
			String title = Options.trim(f.get("title"), 200);
			String client = Options.trim(f.get("client"), 200);
			LocalDate date = LocalDate.parse(f.get("date"));
			LocalDateTime start = date.atTime(LocalTime.parse(f.get("startTime")));
			LocalDateTime end = date.atTime(LocalTime.parse(f.get("endTime")));
			long salesId = Long.parseLong(f.get("salesId"));
			String ge = f.get("geId");
			Long geId = ge == null || ge.isBlank() ? null : Long.parseLong(ge);
			if (title == null || client == null || end.isBefore(start)) return null;
			return new Parsed(title, client, Options.trim(f.get("location"), 200), start, end, salesId, geId,
					Options.pick(f.get("purpose"), Options.VISIT_PURPOSES, "OTHER"),
					Options.trim(f.get("memo"), 5000));
		} catch (RuntimeException e) {
			return null;
		}
	}

	private String invalid(Map<String, String> f, Model model) {
		formOptions(model);
		model.addAttribute("f", f);
		model.addAttribute("error", "schedule.err.invalid");
		return "schedule/form";
	}

	private void formOptions(Model model) {
		List<Member> sales = new ArrayList<>(members.findActiveByDept("SALES"));
		sales.addAll(members.findActiveByDept("MANAGER"));
		model.addAttribute("salesList", sales);
		model.addAttribute("geList", members.findActiveByDept("GE"));
		model.addAttribute("purposes", Options.VISIT_PURPOSES);
		model.addAttribute("statuses", Options.VISIT_STATUSES);
	}

	private Visit find(long id) {
		return visits.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
