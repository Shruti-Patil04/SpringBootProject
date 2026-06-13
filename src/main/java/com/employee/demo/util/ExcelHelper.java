package com.employee.demo.util;

import com.employee.demo.entity.ExcelFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelHelper {

    // ---------------- SAFE CELL READER ----------------
    private static String getCellValue(Cell cell) {

        if (cell == null) return "";

        switch (cell.getCellType()) {

            case STRING:
                return cell.getStringCellValue();

            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                return cell.getCellFormula();

            default:
                return "";
        }
    }

    // ---------------- READ EXCEL ----------------
    public static List<ExcelFile> readExcel(InputStream is) {

        List<ExcelFile> list = new ArrayList<>();

        try (XSSFWorkbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            // skip header
            if (rows.hasNext()) rows.next();

            while (rows.hasNext()) {

                Row row = rows.next();

                ExcelFile e = new ExcelFile();

                e.setAccountHolderName(getCellValue(row.getCell(0)));
                e.setBankName(getCellValue(row.getCell(1)));
                e.setAccountNumber(getCellValue(row.getCell(2)));
                e.setIfscCode(getCellValue(row.getCell(3)));
                e.setBranchName(getCellValue(row.getCell(4)));

                String loanStr = getCellValue(row.getCell(5));
                e.setLoanAmount(loanStr.isEmpty() ? 0 : Double.parseDouble(loanStr));

                list.add(e);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error reading Excel file: " + e.getMessage());
        }

        return list;
    }

    // ---------------- WRITE EXCEL ----------------
    public static ByteArrayInputStream writeExcel(List<ExcelFile> records) {

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Loan Data");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Account Holder");
            header.createCell(2).setCellValue("Bank");
            header.createCell(3).setCellValue("Account Number");
            header.createCell(4).setCellValue("IFSC");
            header.createCell(5).setCellValue("Branch");
            header.createCell(6).setCellValue("Loan Amount");

            int rowNum = 1;

            for (ExcelFile r : records) {

                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(r.getId() == null ? 0 : r.getId());
                row.createCell(1).setCellValue(r.getAccountHolderName());
                row.createCell(2).setCellValue(r.getBankName());
                row.createCell(3).setCellValue(r.getAccountNumber());
                row.createCell(4).setCellValue(r.getIfscCode());
                row.createCell(5).setCellValue(r.getBranchName());
                row.createCell(6).setCellValue(r.getLoanAmount());
            }

            workbook.write(out);

            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Error generating Excel file: " + e.getMessage());
        }
    }
}