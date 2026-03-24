package com.ak.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ak.entity.CourseDetails;

public interface ICourseDetailsRepository extends JpaRepository<CourseDetails, Long> {

	@Query("SELECT DISTINCT(courseCategory) FROM CourseDetails")
	public Set<String> getUniqueCourseCategories();
	
	@Query("SELECT DISTINCT(facultyName) FROM CourseDetails")
	public Set<String> getUniqueFacultyNames();
	
	@Query("SELECT DISTINCT(trainingMode) FROM CourseDetails")
	public Set<String> getUniqueTraningMode();
}
