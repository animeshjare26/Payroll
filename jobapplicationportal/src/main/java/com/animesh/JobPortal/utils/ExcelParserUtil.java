package com.animesh.JobPortal.utils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ExcelParserUtil {

    public List<Map<String, String>> readExcel(String filePath) {
        List<Map<String, String>> rows = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(new File(filePath))) {
            Sheet sheet = workbook.getSheetAt(0);

            Row header = sheet.getRow(0);
            if (header == null) throw new RuntimeException("Excel header missing");

            List<String> columns = new ArrayList<>();
            header.forEach(cell -> columns.add(cell.getStringCellValue()));

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> map = new HashMap<>();

                for (int j = 0; j < columns.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    map.put(columns.get(j), cell != null ? cell.toString().trim() : "");
                }

                rows.add(map);
            }

        } catch (Exception e) {
            throw new RuntimeException("Invalid Excel file: " + e.getMessage(), e);
        }

        return rows;
    }
}

