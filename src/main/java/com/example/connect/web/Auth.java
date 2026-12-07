package com.example.connect.web;

import com.example.connect.config.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Auth {
	private Auth() {}

	static boolean isAdmin(LoginUser u) {
		return u.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
	}

	/** 本人または管理者のみ */
	static void requireOwnerOrAdmin(LoginUser u, long ownerId) {
		if (!isAdmin(u) && u.getMemberId() != ownerId) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
	}
}
