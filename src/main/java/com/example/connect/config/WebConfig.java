package com.example.connect.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import java.util.Locale;

/** 画面の言語は日本語に固定 */
@Configuration
public class WebConfig {

	@Bean
	LocaleResolver localeResolver() {
		return new FixedLocaleResolver(Locale.JAPAN);
	}
}
