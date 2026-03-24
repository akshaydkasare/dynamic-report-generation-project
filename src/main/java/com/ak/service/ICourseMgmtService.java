package com.ak.service;

import java.util.List;
import java.util.Set;

import com.ak.dto.SearchInputs;
import com.ak.dto.SearchResults;

import jakarta.servlet.http.HttpServletResponse;

public interface ICourseMgmtService {
	
	public Set<String> showAllCourseCategories();
	public Set<String> showAllTraningModes();
	public Set<String> showAllFaculties();
	
	public List<SearchResults> showCoursesByFilters(SearchInputs inputs);
	
	public void generatePdfReport(SearchInputs inputs, HttpServletResponse res) throws Exception;
	public void generateExcelReport(SearchInputs inputs, HttpServletResponse res) throws Exception;
	
	public void generatePdfReportAllData(HttpServletResponse res) throws Exception;
	public void generateExcelReportAllData(HttpServletResponse res) throws Exception;
}
