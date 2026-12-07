package com.example.connect.web;

import com.example.connect.repo.MemberRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** ログイン / 新規登録（登録後は「承認待ち」→ 管理者の承認でログイン可能） */
@Controller
public class AuthController {
	private final MemberRepo members;
	private final PasswordEncoder encoder;

	public AuthController(MemberRepo members, PasswordEncoder encoder) {
		this.members = members;
		this.encoder = encoder;
	}

	@GetMapping("/login")
	public String login() { return "login"; }

	@GetMapping("/signup")
	public String signupForm(Model model) {
		model.addAttribute("f", Map.of());
		return "signup";
	}

	@PostMapping("/signup")
	public String signup(@RequestParam Map<String, String> f, Model model) {
		String loginId = Options.trim(f.get("loginId"), 50);
		String pw = f.getOrDefault("password", "");
		String name = Options.trim(f.get("name"), 50);
		String dept = f.get("dept");

		List<String> errors = new ArrayList<>();
		if (loginId == null || !loginId.matches("[A-Za-z0-9._-]{4,50}")) errors.add("signup.err.loginId");
		else if (members.existsLoginId(loginId)) errors.add("signup.err.loginIdTaken");
		if (pw.length() < 8) errors.add("signup.err.password");
		else if (!pw.equals(f.get("password2"))) errors.add("signup.err.passwordMatch");
		if (name == null) errors.add("signup.err.name");
		if (!Options.DEPTS.contains(dept)) errors.add("signup.err.dept");

		if (!errors.isEmpty()) {
			model.addAttribute("errors", errors);
			model.addAttribute("f", f);
			return "signup";
		}
		members.insert(loginId, encoder.encode(pw), name, Options.trim(f.get("nameKana"), 50), dept,
				Options.trim(f.get("position"), 50), Options.trim(f.get("email"), 100),
				Options.trim(f.get("phone"), 30), "USER", "PENDING");
		return "redirect:/login?signed";
	}
}
