package com.ak.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="COURSE_DETAILS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetails {

	@Id
	@SequenceGenerator(name="report_seq_gen", sequenceName = "report_seq", allocationSize = 1, initialValue = 1)
	@GeneratedValue(generator = "report_seq_gen", strategy = GenerationType.SEQUENCE)
	@Column(name="ID")
	private Long id;
	@Column(name="CourseName", length=50)
	private String courseName;
	@Column(name="Location", length=50)
	private String location;
	@Column(name="CourseCategory",length=30)
	private String courseCategory;
	@Column(name="FacultyName",length=30)
	private String facultyName;
	@Column(name="Fee")
	private Double fee;
	@Column(name="AdminName", length=50)
	private String adminName;
	@Column(name="AdminContact")
	private Long adminContact;
	@Column(name="TrainingMode", length=30)
	private String trainingMode;
	@Column(name="StartDateTime")
	private LocalDateTime startDate;
	@Column(name="Status", length=10)
	private String courseStatus;
	
	@CreationTimestamp
	@Column(name="CreatedOn",insertable = true, updatable = false)
	private LocalDateTime createdOn;
	
	@UpdateTimestamp
	@Column(name="UpdatedOn",updatable = true, insertable=false)
	private LocalDateTime updatedOn;
	
}
