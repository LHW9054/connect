package com.example.connect.web;

import com.example.connect.config.LoginUser;
import com.example.connect.domain.Comment;
import com.example.connect.domain.Member;
import com.example.connect.domain.Post;
import com.example.connect.repo.BoardRepo;
import com.example.connect.repo.MemberRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/** 掲示板（お知らせ / 提案 / 質問 / フリー）+ コメント */
@Controller
@RequestMapping("/board")
public class BoardController {
	private final BoardRepo board;
	private final MemberRepo members;

	public BoardController(BoardRepo board, MemberRepo members) {
		this.board = board;
		this.members = members;
	}

	@GetMapping
	public String list(@RequestParam(required = false) String cat, @RequestParam(required = false) String q,
			Model model) {
		model.addAttribute("posts", board.list(cat, q, 200));
		model.addAttribute("categories", Options.POST_CATEGORIES);
		model.addAttribute("cat", cat);
		model.addAttribute("q", q);
		return "board/list";
	}

	@GetMapping("/new")
	public String newForm(@AuthenticationPrincipal LoginUser user, Model model) {
		model.addAttribute("categories", allowedCategories(user));
		model.addAttribute("f", Map.of("category", "IDEA"));
		return "board/form";
	}

	@PostMapping
	public String create(@RequestParam Map<String, String> f, @AuthenticationPrincipal LoginUser user, Model model,
			RedirectAttributes ra) {
		String title = Options.trim(f.get("title"), 200);
		String content = Options.trim(f.get("content"), 20000);
		List<String> cats = allowedCategories(user);
		if (title == null || content == null || !cats.contains(f.get("category"))) {
			model.addAttribute("categories", cats);
			model.addAttribute("f", f);
			model.addAttribute("error", "board.err.invalid");
			return "board/form";
		}
		long id = board.insert(user.getMemberId(), f.get("category"), title, content);
		ra.addFlashAttribute("toast", "toast.saved");
		return "redirect:/board/" + id;
	}

	@GetMapping("/{id}")
	public String detail(@PathVariable long id, Model model) {
		find(id);
		board.incViews(id);
		model.addAttribute("p", find(id));
		model.addAttribute("comments", board.comments(id));
		return "board/detail";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable long id, @AuthenticationPrincipal LoginUser user, RedirectAttributes ra) {
		Auth.requireOwnerOrAdmin(user, find(id).memberId());
		board.delete(id);
		ra.addFlashAttribute("toast", "toast.deleted");
		return "redirect:/board";
	}

	@PostMapping("/{id}/comments")
	public String comment(@PathVariable long id, @RequestParam String content, @AuthenticationPrincipal LoginUser user) {
		find(id);
		String c = Options.trim(content, 5000);
		if (c != null) board.insertComment(id, user.getMemberId(), c);
		return "redirect:/board/" + id + "#comments";
	}

	@PostMapping("/comments/{cid}/delete")
	public String deleteComment(@PathVariable long cid, @AuthenticationPrincipal LoginUser user) {
		Comment c = board.findComment(cid).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		Auth.requireOwnerOrAdmin(user, c.memberId());
		board.deleteComment(cid);
		return "redirect:/board/" + c.postId() + "#comments";
	}

	/** お知らせは管理者・上長のみ投稿可 */
	private List<String> allowedCategories(LoginUser user) {
		Member me = members.findById(user.getMemberId()).orElseThrow();
		if (Auth.isAdmin(user) || "MANAGER".equals(me.dept())) return Options.POST_CATEGORIES;
		return Options.POST_CATEGORIES.stream().filter(c -> !c.equals("NOTICE")).toList();
	}

	private Post find(long id) {
		return board.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
