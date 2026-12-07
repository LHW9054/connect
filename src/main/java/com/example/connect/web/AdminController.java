package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.repo.MemberRepo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** 管理者: 登録の承認・却下、権限・所属の変更 */
@Controller
@RequestMapping("/admin/members")
public class AdminController {
	private final MemberRepo members;

	public AdminController(MemberRepo members) { this.members = members; }

	@GetMapping
	public String list(Model model) {
		model.addAttribute("pending", members.findByStatus("PENDING"));
		model.addAttribute("all", members.findAll().stream().filter(m -> !"PENDING".equals(m.status())).toList());
		return "admin/members";
	}

	@PostMapping("/{id}/status")
	public String status(@PathVariable long id, @RequestParam String status, @AuthenticationPrincipal LoginUser user,
			RedirectAttributes ra) {
		if (id != user.getMemberId() && List.of("ACTIVE", "REJECTED", "PENDING").contains(status)) {
			members.updateStatus(id, status);
			ra.addFlashAttribute("toast", "ACTIVE".equals(status) ? "toast.approved" : "toast.saved");
		}
		return "redirect:/admin/members";
	}

	@PostMapping("/{id}/role")
	public String role(@PathVariable long id, @RequestParam String role, @AuthenticationPrincipal LoginUser user,
			RedirectAttributes ra) {
		if (id != user.getMemberId() && List.of("ADMIN", "USER").contains(role)) {
			members.updateRole(id, role);
			ra.addFlashAttribute("toast", "toast.saved");
		}
		return "redirect:/admin/members";
	}

	@PostMapping("/{id}/dept")
	public String dept(@PathVariable long id, @RequestParam String dept, @RequestParam(required = false) String position,
			RedirectAttributes ra) {
		if (Options.DEPTS.contains(dept)) {
			members.updateDept(id, dept, Options.trim(position, 50));
			ra.addFlashAttribute("toast", "toast.saved");
		}
		return "redirect:/admin/members";
	}
}
