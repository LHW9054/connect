package com.example.connect.config;

import com.example.connect.repo.MemberRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 初回起動時に管理者アカウントを自動作成（application-local.properties の connect.admin.*） */
@Component
public class AdminInitializer implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

	private final MemberRepo members;
	private final PasswordEncoder encoder;
	@Value("${connect.admin.login-id:}") private String loginId;
	@Value("${connect.admin.password:}") private String password;

	public AdminInitializer(MemberRepo members, PasswordEncoder encoder) {
		this.members = members;
		this.encoder = encoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (loginId.isBlank() || password.isBlank()) {
			log.warn("connect.admin.login-id / connect.admin.password が未設定のため、管理者アカウントを作成しませんでした。");
			return;
		}
		if (members.existsLoginId(loginId)) return;
		members.insert(loginId, encoder.encode(password), "管理者", "かんりしゃ", "MANAGER", "システム管理",
				null, null, "ADMIN", "ACTIVE");
		log.info("管理者アカウントを作成しました: {}", loginId);
	}
}
