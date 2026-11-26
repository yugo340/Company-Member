package com.example.demo.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Attendance;
import com.example.demo.entity.User;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.UserRepository;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {
	
	private final AttendanceRepository attendanceRepository;
	private final UserRepository userRepository;
	
	public AttendanceController(AttendanceRepository attendanceRepository, UserRepository userRepository) {
		this.attendanceRepository = attendanceRepository;
		this.userRepository = userRepository;
	}
	
	// ログイン中のUserエンティティを取得するヘルパーメソッド
	private User getLoginUser(UserDetails userDetails) {
		return userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
	}
	
	// 勤怠画面の表示
	@GetMapping
	public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		User loginUser = getLoginUser(userDetails);
		LocalDate today = LocalDate.now();
		
		// 今日の勤怠状況を取得
		Attendance todayAttendance = attendanceRepository.findByUserAndWorkDate(loginUser, today).orElse(null);
		// 過去の履歴一覧を取得
		List<Attendance> history = attendanceRepository.findByUserOrderByWorkDateDesc(loginUser);
		
		model.addAttribute("todayAttendance", todayAttendance);
		model.addAttribute("history", history);
		model.addAttribute("today", today);
		return "attendance";
	}
	
	// 出勤打刻
	@PostMapping("/clock-in")
	public String clockIn(@AuthenticationPrincipal UserDetails userDetails) {
		User loginUser = getLoginUser(userDetails);
		LocalDate today = LocalDate.now();
		
		Attendance attendance = attendanceRepository.findByUserAndWorkDate(loginUser, today)
				.orElseGet(() -> {
					Attendance newAtt = new Attendance();
					newAtt.setUser(loginUser);
					newAtt.setWorkDate(today);
					newAtt.setWorkType("NORMAL");
					return newAtt;
				});
		
		// まだ今日出勤していなければ新規作成して保存
		if (attendanceRepository.findByUserAndWorkDate(loginUser,  today).isEmpty()) {
			attendance.setClockIn(LocalTime.now());
			attendanceRepository.save(attendance);
		}
		return "redirect:/attendance";
	}
	
	// 退勤打刻
	@PostMapping("/clock-out")
	public String clockOut(@AuthenticationPrincipal UserDetails userDetails,
						   @RequestParam(defaultValue = "60") Integer breakMinutes) {
		User loginUser = getLoginUser(userDetails);
		LocalDate today = LocalDate.now();
		
		// 今日の出勤データが存在し、まだ退勤していなければ退勤時刻をセット
		attendanceRepository.findByUserAndWorkDate(loginUser,  today).ifPresent(attendance -> {
			if (attendance.getClockIn() != null && attendance.getClockOut() == null) {
				attendance.setClockOut(LocalTime.now());
				attendance.setBreakMinutes(breakMinutes);
				attendanceRepository.save(attendance);
			}
		});
		return "redirect:/attendance";
	}
	
	// 追加：有給休暇(全休・半休) や勤務区分の登録・更新
	@PostMapping("/leave")
	public String registerLeave(@AuthenticationPrincipal UserDetails userDetails,
								@RequestParam LocalDate workDate,
								@RequestParam String workType,
								@RequestParam(required = false) LocalTime clockIn,
								@RequestParam(required = false) LocalTime clockOut,
								@RequestParam(defaultValue = "0") Integer breakMinutes) {
		User loginUser = getLoginUser(userDetails);
		
		Attendance attendance = attendanceRepository.findByUserAndWorkDate(loginUser, workDate)
				.orElseGet(() -> {
					Attendance newAtt = new Attendance();
					newAtt.setUser(loginUser);
					newAtt.setWorkDate(workDate);
					return newAtt;
				});
		
		attendance.setWorkType(workType);
		attendance.setBreakMinutes(breakMinutes);
		// 全休の場合は出勤退勤時刻をクリア
		if ("PAID_FULL".equals(workType)) {
			attendance.setClockIn(null);
			attendance.setClockOut(null);
		} else {
			attendance.setClockIn(clockIn);
			attendance.setClockOut(clockOut);
		}
		attendanceRepository.save(attendance);
		return "redirect:/attendance";
	}
}