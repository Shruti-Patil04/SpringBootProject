package com.employee.demo.services;

import com.employee.demo.entity.ExcelFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelFileService {
    private static final Logger log = LoggerFactory.getLogger(ExcelFileService.class);
    private final JdbcTemplate jdbcTemplate;

    public ExcelFileService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String getValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue()).trim();
            default: return cell.toString().trim();
        }
    }

    private Double safeDouble(String val) {
        try {
            return Double.parseDouble(val.replace(",", "").trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    // Upload
    public String uploadExcel(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        log.info("UPLOAD STARTED at: {}", startTime);
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            List<ExcelFile> list = new ArrayList<>();

            for(int i=1;i<= sheet.getLastRowNum();i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String first = getValue(row.getCell(0));

                if (first.equalsIgnoreCase("id") || first.equalsIgnoreCase("account holder name") || first.equalsIgnoreCase("bank name")) {
                    continue;
                }

                ExcelFile e = new ExcelFile();
                e.setAccountHolderName(getValue(row.getCell(1)));
                e.setBankName(getValue(row.getCell(2)));
                e.setAccountNumber(getValue(row.getCell(3)));
                e.setIfscCode(getValue(row.getCell(4)));
                e.setBranchName(getValue(row.getCell(5)));
                String loan = getValue(row.getCell(6));
                e.setLoanAmount(safeDouble(loan));
                list.add(e);
            }

            String sql = "INSERT INTO excel_file (account_holder_name, bank_name, account_number, ifsc_code, branch_name, loan_amount) VALUES (?,?,?,?,?,?)";
            jdbcTemplate.batchUpdate(sql, list, list.size(), (ps, e) -> {
                ps.setString(1, e.getAccountHolderName());
                ps.setString(2, e.getBankName());
                ps.setString(3, e.getAccountNumber());
                ps.setString(4, e.getIfscCode());
                ps.setString(5, e.getBranchName());
                ps.setDouble(6, e.getLoanAmount());
            });
            long endTime = System.currentTimeMillis();

            log.info("UPLOAD COMPLETED at: {}", endTime);
            log.info("TOTAL RECORDS: {}", list.size());
            log.info("UPLOAD TIME TAKEN: {} ms", (endTime - startTime));

            return "UPLOAD SUCCESS: " + list.size() + " records | Time: " + (endTime - startTime) + " ms";
        } catch(Exception e){
            long endTime = System.currentTimeMillis();
            log.error("UPLOAD FAILED at: {}", endTime, e);
            log.info("TIME BEFORE FAILURE: {} ms", (endTime - startTime));
            throw new RuntimeException("Upload failed");
        }
    }

    //Download
    public byte[] downloadExcel(int limit) {
        long startTime = System.currentTimeMillis();
        log.info("DOWNLOAD STARTED at: {}", startTime);
        String sql = "SELECT * FROM(select * from excel_file order by id desc limit ?) t order by id asc";
        List<ExcelFile> list = jdbcTemplate.query(sql,
                (rs, rowNum) -> {
                    ExcelFile e = new ExcelFile();
                    e.setId(rs.getLong("id"));
                    e.setAccountHolderName(rs.getString("account_holder_name"));
                    e.setBankName(rs.getString("bank_name"));
                    e.setAccountNumber(rs.getString("account_number"));
                    e.setIfscCode(rs.getString("ifsc_code"));
                    e.setBranchName(rs.getString("branch_name"));
                    e.setLoanAmount(rs.getDouble("loan_amount"));
                    return e;
                }, limit);
        byte[] file = createExcel(list);
        long endTime = System.currentTimeMillis();
        log.info("DOWNLOAD COMPLETED at: {}", endTime);
        log.info("TOTAL RECORDS: {}", list.size());
        log.info("DOWNLOAD TIME TAKEN: {} ms", (endTime - startTime));
        return file;
    }

    // create excel file
    private byte[] createExcel(List<ExcelFile> data) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Loans");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Account Holder");
            header.createCell(2).setCellValue("Bank");
            header.createCell(3).setCellValue("Account No");
            header.createCell(4).setCellValue("IFSC");
            header.createCell(5).setCellValue("Branch");
            header.createCell(6).setCellValue("Loan Amount");

            int rowNum = 1;
            for (ExcelFile e : data) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(e.getId());
                row.createCell(1).setCellValue(e.getAccountHolderName());
                row.createCell(2).setCellValue(e.getBankName());
                row.createCell(3).setCellValue(e.getAccountNumber());
                row.createCell(4).setCellValue(e.getIfscCode());
                row.createCell(5).setCellValue(e.getBranchName());
                row.createCell(6).setCellValue(e.getLoanAmount());
            }
            workbook.write(out);
            return out.toByteArray();
        } catch(Exception e) {
            log.error("Excel creation failed: {}", e.getMessage(), e);
            throw new RuntimeException("Download failed");
        }
    }
}