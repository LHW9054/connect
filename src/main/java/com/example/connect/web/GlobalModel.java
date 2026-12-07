package com.example.connect.web;

import jakarta.servlet.http.HttpServletRequest;
import com.example.connect.config.LoginUser;
import com.example.connect.domain.Member;
import com.example.connect.repo.MemberRepo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/** 全画面共通の値: ログイン中の社員(me)、現在のパス、承認待ち件数 */
@ControllerAdvice
public class GlobalModel {
	private final MemberRepo members;

	public GlobalModel(MemberRepo members) { this.members = members; }

	@ModelAttribute("me")
	public Member me(@AuthenticationPrincipal LoginUser user) {
		return user == null ? null : members.findById(user.getMemberId()).orElse(null);
	}

	@ModelAttribute("path")
	public String path(HttpServletRequest req) { return req.getRequestURI(); }

	@ModelAttribute("pendingCount")
	public int pendingCount(@AuthenticationPrincipal LoginUser user) {
		if (user == null || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return 0;
		return members.countPending();
	}

	@ModelAttribute("depts")
	public List<String> depts() { return Options.DEPTS; }
}
