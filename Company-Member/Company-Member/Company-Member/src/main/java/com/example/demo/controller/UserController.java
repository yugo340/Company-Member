package com.example.demo.controller;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Controller
public class UserController {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	// コンストラクタで PasswordEncoder も受け取るように変更
	
	public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	// 【Read】一覧表示
	@GetMapping("/users")
	public String userList(Model model) {
		// DBから全ユーザーを取得して "users" という名前で画面に渡す
		List<User> users = userRepository.findAll();
		model.addAttribute("users", users);
		return "users"; // templates/users.html を表示
	}
	
	// 【Create】新規登録画面の表示
	@GetMapping("/users/new")
	public String newUserForm(Model model) {
		model.addAttribute("user", new User());
		return "user-form"; // 新規・編集共通の入力フォーム画面
	}
	
	// 【Create / Update】登録・更新の保存処理
	@PostMapping("/users/save")
	public String saveUser(@ModelAttribute User user) {
		// パスワードが入力されている場合はハッシュ化してセット
		if (user.getPassword() != null && !user.getPassword().isEmpty()) {
			user.setPassword(passwordEncoder.encode(user.getPassword()));
		} else if (user.getId() != null) {
			// 変種時にパスワードが空欄なら、元のパスワードを維持する
			User existingUser = userRepository.findById(user.getId()).orElseThrow();
			user.setPassword(existingUser.getPassword());
		}
		userRepository.save(user);
		return "redirect:/users"; // 保存後は一覧画面へリダイレクト
	}
	
	// 【Update】編集画面の表示
	@GetMapping("/users/edit/{id}")
	public String editUserForm(@PathVariable Long id, Model model) {
		User user = userRepository.findById(id).orElseThrow();
		user.setPassword(""); // セキュリティのため編集画面のパスワード欄は空にしておく
		model.addAttribute("user", user);
		return "user-form";
	}
	
	// 【Delete】削除処理
	@PostMapping("/users/delete/{id}")
	public String deleteUser(@PathVariable Long id) {
		userRepository.deleteById(id);
		return "redirect:/users";
		}
}