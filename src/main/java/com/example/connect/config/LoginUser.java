package com.example.connect.config;

import com.example.connect.domain.Member;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/** ログイン中の社員（Spring Securityのユーザー + 社員ID） */
public class LoginUser extends User {
	private final long memberId;

	public LoginUser(Member m) {
		super(m.loginId(), m.passwordHash(),
				"ACTIVE".equals(m.status()),          // 承認前はログイン不可 (DisabledException)
				true, true,
				!"REJECTED".equals(m.status()),       // 却下・停止されたアカウント (LockedException)
				List.of(new SimpleGrantedAuthority("ROLE_" + m.role())));
		this.memberId = m.id();
	}

	public long getMemberId() { return memberId; }
}
