package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.domain.StudyLog;
import com.example.connect.repo.MemberRepo;
import com.example.connect.repo.StudyRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Map;

/** 学習記録（誰が何をどれだけ学んだかを共有） */
@Controller
@RequestMapping("/study")
public class StudyController {
	private final StudyRepo study;
	private final MemberRepo members;

	public StudyController(StudyRepo study, MemberRepo members) {
		this.study = study;
		this.members = members;
	}

	@GetMapping
	public String list(@RequestParam(required = false) Long member, @RequestParam(required = false) String category,
			@AuthenticationPrincipal LoginUser user, Model model) {
		LocalDate m1 = LocalDate.now().withDayOfMonth(1);
		model.addAttribute("logs", study.search(member, category, 100));
		model.addAttribute("ranking", study.ranking(m1, m1.plusMonths(1)));
		model.addAttribute("myMinutes", study.sumMinutes(user.getMemberId(), m1, m1.plusMonths(1)));
		model.addAttribute("categories", Options.STUDY_CATEGORIES);
		model.addAttribute("memberList", members.findByStatus("ACTIVE"));
		model.addAttribute("selMember", member);
		model.addAttribute("selCategory", category);
		return "study/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("categories", Options.STUDY_CATEGORIES);
		model.addAttribute("f", Map.of("studyDate", LocalDate.now().toString(), "minutes", "60", "category", "PRODUCT"));
		return "study/form";
	}

	@PostMapping
	public String create(@RequestParam Map<String, String> f, @AuthenticationPrincipal LoginUser user, Model model,
			RedirectAttributes ra) {
		String title = Options.trim(f.get("title"), 200);
		LocalDate date;
		int minutes;
		try {
			date = LocalDate.parse(f.get("studyDate"));
			minutes = Integer.parseInt(f.getOrDefault("minutes", "0"));
		} catch (RuntimeException e) {
			date = null;
			minutes = -1;
		}
		if (title == null || date == null || minutes < 0 || minutes > 24 * 60) {
			model.addAttribute("categories", Options.STUDY_CATEGORIES);
			model.addAttribute("f", f);
			model.addAttribute("error", "study.err.invalid");
			return "study/form";
		}
		study.insert(user.getMemberId(), date, Options.pick(f.get("category"), Options.STUDY_CATEGORIES, "OTHER"),
				title, minutes, Options.trim(f.get("content"), 20000));
		ra.addFlashAttribute("toast", "toast.saved");
		return "redirect:/study";
	}

	@GetMapping("/{id}")
	public String detail(@PathVariable long id, Model model) {
		model.addAttribute("s", find(id));
		return "study/detail";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable long id, @AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		StudyLog s = find(id);
		Auth.requireOwnerOrAdmin(user, s.memberId());
		study.delete(id);
		ra.addFlashAttribute("toast", "toast.deleted");
		return "redirect:/study";
	}

	private StudyLog find(long id) {
		return study.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
