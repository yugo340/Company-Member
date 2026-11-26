package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	@Override
	public void run(String... args) throws Exception {
		// "admin" というy－ざーがまだDBに意なん場合のみ登録する (再起動時の重複エラー防止)
		if (userRepository.findByUsername("admin").isEmpty()) {
			User user = new User();
			user.setUsername("admin");
			// パスワード "password" をBCryptでハッシュ化してセット
			user.setPassword(passwordEncoder.encode("password"));
			
			userRepository.save(user);
			System.out.println("テスト用ユーザー (admin / password) を登録しました！");
		}
	}
}