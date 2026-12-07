package com.example.connect.config;

import com.example.connect.repo.MemberRepo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(a -> a
						.requestMatchers("/login", "/signup", "/signup/done", "/css/**", "/js/**", "/img/**",
								"/favicon.ico", "/error").permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.anyRequest().authenticated())
				.formLogin(f -> f
						.loginPage("/login")
						.usernameParameter("loginId")
						.defaultSuccessUrl("/", true)
						.failureHandler((req, res, ex) -> {
							String reason = ex instanceof DisabledException ? "pending"
									: ex instanceof LockedException ? "rejected" : "error";
							res.sendRedirect(req.getContextPath() + "/login?" + reason);
						})
						.permitAll())
				.logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());
		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(MemberRepo members) {
		return loginId -> members.findByLoginId(loginId)
				.map(LoginUser::new)
				.orElseThrow(() -> new UsernameNotFoundException(loginId));
	}
}
