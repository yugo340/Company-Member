package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// ログイン画面やCSS等は認証なしでアクセス許可
				.requestMatchers("/login", "/css/**").permitAll()
				// 個別の権限ルール
				.requestMatchers("/users/new", "/users/save", "/users/edit/**", "/users/delete/**").hasRole("ADMIN")
				.requestMatchers("/users").hasAnyRole("ADMIN", "USER")
				// それ以外はすべてログインが必要
				.anyRequest().authenticated()
			)
			.formLogin(login -> login
				.loginPage("/login")              // ログイン画面のURL
				.defaultSuccessUrl("/home", true) // ログイン成功後の遷移先
				.permitAll()
			)
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout") // ログアウト後の遷移先
				.permitAll()
			);
		return http.build();
	}
	
	// パスワードをハッシュ化(BCrypt) するための設定
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
