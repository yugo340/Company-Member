package com.example.demo.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "attendances")
public class Attendance {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	// どのユーザーの勤怠か
	@ManyToOne
	@JoinColumn(name = "user_id" , nullable = false)
	private User user;
	
	@Column(nullable = false)
	private LocalDate workDate;
	
	private LocalTime clockIn;
	
	private LocalTime clockOut;
	
	// 休憩時間 (分単位、デフォルト60分など)
	@Column(nullable = false)
	private Integer breakMinutes = 0;
	
	// 勤務・休憩区分
	@Column(nullable = false)
	private String workType = "NORMAL";
	
	private String note;
	
	// --- ゲッター・セッター ---

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public LocalDate getWorkDate() {
		return workDate;
	}

	public void setWorkDate(LocalDate workDate) {
		this.workDate = workDate;
	}

	public LocalTime getClockIn() {
		return clockIn;
	}

	public void setClockIn(LocalTime clockIn) {
		this.clockIn = clockIn;
	}

	public LocalTime getClockOut() {
		return clockOut;
	}

	public void setClockOut(LocalTime clockOut) {
		this.clockOut = clockOut;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Integer getBreakMinutes() {
		return breakMinutes;
	}

	public void setBreakMinutes(Integer breakMinutes) {
		this.breakMinutes = breakMinutes;
	}

	public String getWorkType() {
		return workType;
	}

	public void setWorkType(String workType) {
		this.workType = workType;
	}
	
	
	
}