package com.ak.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ak.dto.SearchInputs;
import com.ak.dto.SearchResults;
import com.ak.service.ICourseMgmtService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/reporting/api")
public class CoursesReportOperationsController {
	
	@Autowired
	private ICourseMgmtService courseService;
	
	@GetMapping("/courses")
	public ResponseEntity<?> fetchCourseCategories(){
		try {
			Set<String> courseInfo = courseService.showAllCourseCategories();
			return new ResponseEntity<Set<String>>(courseInfo,HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	
	@GetMapping("/traning-modes")
	public ResponseEntity<?> fetchTraningModes(){
		try {
			Set<String> traningModeInfo = courseService.showAllTraningModes();
			return new ResponseEntity<Set<String>>(traningModeInfo,HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@GetMapping("/faculties")
	public ResponseEntity<?> fetchFaculties(){
		try {
			Set<String> facultiesInfo=courseService.showAllFaculties();
			return new ResponseEntity<Set<String>>(facultiesInfo, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping("/search")
	public ResponseEntity<?> fetchCoursesByFilters(@RequestBody SearchInputs inputs){
		try {
			List<SearchResults> list = courseService.showCoursesByFilters(inputs);
			return new ResponseEntity<List<SearchResults>>(list, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping("/pdf-report")
	public void showPdfReport(@RequestBody SearchInputs inputs, HttpServletResponse res) {
		try {
			// set the response content type
			res.setContentType("application/pdf");
			//set the content-disposition header to response content going to browser as downloadable file
			res.setHeader("Content-Disposition", "attachment; filename=courses.pdf");
			//user service
			courseService.generatePdfReport(inputs, res);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@PostMapping("/excel-report")
	public void showExcelReport(@RequestBody SearchInputs inputs, HttpServletResponse res) {
		try {
			// set the response content type
			res.setContentType("application/vnd.ms-excel");
			//set the content-disposition header to response content going to browser as downloadable file
			res.setHeader("Content-Disposition", "attachment; filename=courses.xls");
			//user service
			courseService.generateExcelReport(inputs, res);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@GetMapping("/all-pdf-report")
	public void showPdfReportAllData(HttpServletResponse res) {
		try {
			// set the response content type
			res.setContentType("application/pdf");
			//set the content-disposition header to response content going to browser as downloadable file
			res.setHeader("Content-Disposition", "attachment; filename=courses.pdf");
			//user service
			courseService.generatePdfReportAllData(res);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@GetMapping("/all-excel-report")
	public void showExcelReportAllData(HttpServletResponse res) {
		try {
			// set the response content type
			res.setContentType("application/vnd.ms-excel");
			//set the content-disposition header to response content going to browser as downloadable file
			res.setHeader("Content-Disposition", "attachment; filename=courses.xls");
			//user service
			courseService.generateExcelReportAllData(res);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	

}
