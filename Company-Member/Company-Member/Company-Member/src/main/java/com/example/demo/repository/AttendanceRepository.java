package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Attendance;
import com.example.demo.entity.User;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
	// 特定ユーザーの勤怠履歴を日付の新しい順に取得
	List<Attendance> findByUserOrderByWorkDateDesc(User user);
	
	// 特定ユーザーの「指定日(今日)」の勤怠データを取得
	Optional<Attendance> findByUserAndWorkDate(User user, LocalDate workDate);
}