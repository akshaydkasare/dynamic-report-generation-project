package com.ak.service;

import java.awt.Color;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ak.dto.SearchInputs;
import com.ak.dto.SearchResults;
import com.ak.entity.CourseDetails;
import com.ak.repository.ICourseDetailsRepository;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class CourseMgmtService implements ICourseMgmtService {

	@Autowired
	private ICourseDetailsRepository courseRepo;
	
	@Override
	public Set<String> showAllCourseCategories() {
		return courseRepo.getUniqueCourseCategories();
	}

	@Override
	public Set<String> showAllTraningModes() {
		return courseRepo.getUniqueTraningMode();
	}

	@Override
	public Set<String> showAllFaculties() {
		return courseRepo.getUniqueFacultyNames();
	}

	@Override
	public List<SearchResults> showCoursesByFilters(SearchInputs inputs) {
		//get NonNull and Non Empty String values from the inputs object and prepare Entity object
		// having that non null data and also place that entity object inside Example obj
		CourseDetails entity = new CourseDetails();
		String category=inputs.getCourseCategory();
		if(StringUtils.hasLength(category))
			entity.setCourseCategory(category);
		
		String facultyName=inputs.getFacultyName();
		if(StringUtils.hasLength(facultyName))
			entity.setFacultyName(facultyName);
		
		String traningMode = inputs.getTrainingMode();
		if(StringUtils.hasLength(traningMode))
			entity.setTrainingMode(traningMode);
		
		LocalDateTime startDate = inputs.getStartsOn();
		if(ObjectUtils.isEmpty(startDate))
			entity.setStartDate(startDate);
		
		Example<CourseDetails> example = Example.of(entity);
		
		//perform the search operation with filters data of the Example Entity object
		List<CourseDetails> listEntities = courseRepo.findAll(example);
		//convert List<Entity obj> to List<SearchResults> object
		List<SearchResults> listResults=new ArrayList<SearchResults>();
		listEntities.forEach(course -> {
			SearchResults result = new SearchResults();
			BeanUtils.copyProperties(course, result);
			listResults.add(result);
		});
		return listResults;
	}

	@Override
	public void generatePdfReport(SearchInputs inputs, HttpServletResponse res) throws Exception {
		// get the SearchResult
		List<SearchResults> listResults = showCoursesByFilters(inputs);
		// Create Document object (open pdf)
		Document document = new Document(PageSize.A4);
		// get PdfWriter to write the document and response object
		PdfWriter.getInstance(document, res.getOutputStream());
		//open the document
		document.open();
		//Define Font for the Paragraph
		Font font = FontFactory.getFont(FontFactory.TIMES_BOLD);
		font.setSize(12);
		font.setColor(Color.CYAN);
		
		// create the paragraph having content and above font style
		Paragraph paragraph = new Paragraph("Search Report of courses", font);
		paragraph.setAlignment(paragraph.ALIGN_CENTER);
		// add paragraph to document
		document.add(paragraph);
		
		//Display the Search results as the PDF table
		PdfPTable table = new PdfPTable(10);
		table.setWidthPercentage(100);
		table.setWidths(new float[] {1.0f, 1.0f, 1.0f,1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f});
		table.setSpacingBefore(2.0f);
		
		// prepare hading row cells in the pdf table
		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(Color.GRAY);
		cell.setPadding(5);
		Font cellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
		cellFont.setColor(Color.BLACK);
		
		cell.setPhrase(new Phrase("CourseId", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("CourseName", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Category", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("FacultyName", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Location", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Fee", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Course Status", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Traning Mode", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Admin Contact", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Start Date", cellFont));
		table.addCell(cell);
		
		// add data cells to PdfPtable
		listResults.forEach(result -> {
			table.addCell(String.valueOf(result.getId()));
			table.addCell(result.getCourseName());
			table.addCell(result.getCourseCategory());
			table.addCell(result.getFacultyName());
			table.addCell(result.getLocation());
			table.addCell(String.valueOf(result.getFee()));
			table.addCell(result.getCourseStatus());
			table.addCell(result.getTrainingMode());
			table.addCell(String.valueOf(result.getAdminContact()));
			table.addCell(result.getStartDate().toString());
		});
		// add table to document
		document.add(table);
		//close the document
		document.close();
	}

	@Override
	public void generateExcelReport(SearchInputs inputs, HttpServletResponse res) throws Exception {
		// get the SearchResult
		List<SearchResults> listResults = showCoursesByFilters(inputs);
		
		//Create ExcelWorkBook (Apaches poi api_
		HSSFWorkbook workbook = new HSSFWorkbook();
		// create sheet in the work book
		HSSFSheet sheet1 = workbook.createSheet("CourseDetails");
		// create Heading Row in sheet1
		HSSFRow headerRow = sheet1.createRow(0);
		headerRow.createCell(0).setCellValue("CourseID");
		headerRow.createCell(1).setCellValue("CourseName");
		headerRow.createCell(2).setCellValue("Location");
		headerRow.createCell(3).setCellValue("CourseCategory");
		headerRow.createCell(4).setCellValue("FacultyName");
		headerRow.createCell(5).setCellValue("Fee");
		headerRow.createCell(6).setCellValue("AdminContact");
		headerRow.createCell(7).setCellValue("TraningMode");
		headerRow.createCell(8).setCellValue("StartDate");
		headerRow.createCell(9).setCellValue("CourseStatus");
		
		// add data rows to the sheet
		int i=1;
		for(SearchResults results : listResults) {
			HSSFRow dataRow = sheet1.createRow(i);
			dataRow.createCell(0).setCellValue(results.getId());
			dataRow.createCell(1).setCellValue(results.getCourseName());
			dataRow.createCell(2).setCellValue(results.getLocation());
			dataRow.createCell(3).setCellValue(results.getCourseCategory());
			dataRow.createCell(4).setCellValue(results.getFacultyName());
			dataRow.createCell(5).setCellValue(results.getFee());
			dataRow.createCell(6).setCellValue(results.getAdminContact());
			dataRow.createCell(7).setCellValue(results.getTrainingMode());
			dataRow.createCell(8).setCellValue(results.getStartDate());
			dataRow.createCell(9).setCellValue(results.getCourseStatus());
			i++;
		}
		
		// get OutputStram pointing to response object
		ServletOutputStream outputStream = res.getOutputStream();
		//Write the Excel work book data response object using the above stream
		workbook.write(outputStream);
		//close the stream
		outputStream.close();
		workbook.close();
	}

	@Override
	public void generatePdfReportAllData(HttpServletResponse res) throws Exception {
		// get all the records from db table
		List<CourseDetails> list = courseRepo.findAll();
		//copy List<CourseDetails> to List<SearchResults>
		List<SearchResults> listResults = new ArrayList<>();
		list.forEach(course -> {
			SearchResults result = new SearchResults();
			BeanUtils.copyProperties(course, result);
			listResults.add(result);
		});
		
		// Create Document object (openPdf)
		Document document = new Document(PageSize.A4);
		// get PdfWriter to write to the document and response object
		PdfWriter.getInstance(document, res.getOutputStream());
		//Open the document
		document.open();
		//Define Font for the Paragraph
		Font font = FontFactory.getFont(FontFactory.TIMES_BOLD);
		font.setSize(14);
		font.setColor(Color.CYAN);
		
		// Create the Paragraph having content and above font style
		Paragraph paragraph = new Paragraph("Search Report of Courses", font);
		paragraph.setAlignment(Paragraph.ALIGN_CENTER);
		// add paragraph to document
		document.add(paragraph);
		
		// Display SearchResults as the PDF table
		PdfPTable table = new PdfPTable(10);
		table.setWidthPercentage(100);
		table.setWidths(new float[] {3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f });
		table.setSpacingBefore(2.0f);
		
		//Prepare heading row cells in the pdf table
		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(Color.gray);
		cell.setPadding(5);
		Font  cellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
		cellFont.setColor(Color.BLACK);
		
		cell.setPhrase(new Phrase("Course Id", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Course Name", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Category", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Faculty Name", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Location", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Fees", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Course Status", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Training Mode", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Admin Contact", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("StartDate", cellFont));
		table.addCell(cell);
		
		// add data cells to pdftable
		listResults.forEach(result -> {
			table.addCell(String.valueOf(result.getId()));
			table.addCell(result.getCourseName());
			table.addCell(result.getCourseCategory());
			table.addCell(result.getFacultyName());
			table.addCell(result.getLocation());
			table.addCell(String.valueOf(result.getFee()));
			table.addCell(result.getCourseStatus());
			table.addCell(result.getTrainingMode());
			table.addCell(String.valueOf(result.getAdminContact()));
			table.addCell(result.getStartDate().toString());
		});
		
		// add table to document
		document.add(table);
		// close the document
		document.close();
		
	}

	@Override
	public void generateExcelReportAllData(HttpServletResponse res) throws Exception {
		// get All the records from DB table
		List<CourseDetails> list = courseRepo.findAll();
		// copy List<CourseDetails> to List<SearchResults>
		List<SearchResults> listResults = new ArrayList();
		list.forEach(course -> {
			SearchResults result = new SearchResults();
			BeanUtils.copyProperties(course, result);
			listResults.add(result);
		});
		
		// create ExcelWorkBook (Apache POI api)
		HSSFWorkbook workbook = new HSSFWorkbook();
		//create sheet in the work book
		HSSFSheet sheet1 = workbook.createSheet("CourseDetails");
		// create Heading Row in sheet1
		HSSFRow headerRow = sheet1.createRow(0);
		headerRow.createCell(0).setCellValue("Course Id");
		headerRow.createCell(1).setCellValue("Course Name");
		headerRow.createCell(2).setCellValue("Location");
		headerRow.createCell(3).setCellValue("Course Category");
		headerRow.createCell(4).setCellValue("Faculty Name");
		headerRow.createCell(5).setCellValue("Fee");
		headerRow.createCell(6).setCellValue("Admin Contact");
		headerRow.createCell(7).setCellValue("Training Mode");
		headerRow.createCell(8).setCellValue("Start Date");
		headerRow.createCell(9).setCellValue("Course Status");
		
		//add data rows to the sheet
		int i=1;
		for(SearchResults result: listResults) {
			HSSFRow dataRow = sheet1.createRow(i);
			dataRow.createCell(0).setCellValue(result.getId());
			dataRow.createCell(1).setCellValue(result.getCourseName());
			dataRow.createCell(2).setCellValue(result.getLocation());
			dataRow.createCell(3).setCellValue(result.getCourseCategory());
			dataRow.createCell(4).setCellValue(result.getFacultyName());
			dataRow.createCell(5).setCellValue(result.getFee());
			dataRow.createCell(6).setCellValue(result.getAdminContact());
			dataRow.createCell(7).setCellValue(result.getTrainingMode());
			dataRow.createCell(8).setCellValue(result.getStartDate());
			dataRow.createCell(9).setCellValue(result.getCourseStatus());
			i++;
		}
		
		// get OutputStream pointing to response object
		ServletOutputStream outputStream = res.getOutputStream();
		//Write the Excel work book data response object using the above stream
		workbook.write(outputStream);
		//close the stream
		outputStream.close();
		workbook.close();
	}

}
