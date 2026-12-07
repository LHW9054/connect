package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.domain.Member;
import com.example.connect.repo.MemberRepo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 社員名簿 + マイページ（パスワード変更） */
@Controller
public class MemberController {
	private final MemberRepo members;
	private final PasswordEncoder encoder;

	public MemberController(MemberRepo members, PasswordEncoder encoder) {
		this.members = members;
		this.encoder = encoder;
	}

	@GetMapping("/members")
	public String list(Model model) {
		Map<String, List<Member>> byDept = new LinkedHashMap<>();
		for (String d : Options.DEPTS) byDept.put(d, members.findActiveByDept(d));
		model.addAttribute("byDept", byDept);
		return "members/list";
	}

	@GetMapping("/mypage")
	public String mypage() { return "members/mypage"; }

	@PostMapping("/mypage/password")
	public String changePassword(@RequestParam String current, @RequestParam String password,
			@RequestParam String password2, @AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		Member me = members.findById(user.getMemberId()).orElseThrow();
		if (!encoder.matches(current, me.passwordHash())) ra.addFlashAttribute("error", "mypage.err.current");
		else if (password.length() < 8) ra.addFlashAttribute("error", "signup.err.password");
		else if (!password.equals(password2)) ra.addFlashAttribute("error", "signup.err.passwordMatch");
		else {
			members.updatePassword(me.id(), encoder.encode(password));
			ra.addFlashAttribute("toast", "toast.passwordChanged");
		}
		return "redirect:/mypage";
	}
}
