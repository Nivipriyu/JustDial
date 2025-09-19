//Excel:
package hackaton;
 
import org.apache.poi.ss.usermodel.*;

import org.apache.poi.xssf.usermodel.XSSFCellStyle;

import org.apache.poi.xssf.usermodel.XSSFColor;

import org.apache.poi.xssf.usermodel.XSSFFont;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
 
import java.io.FileOutputStream;

import java.io.IOException;

import java.util.HashMap;

import java.util.List;

import java.util.Map;
 
public class ExcelWriter {
 
    private Workbook workbook;

    private Map<String, Sheet> sheets;

    private Map<String, Integer> rowCounters;

    private String filePath;

    private XSSFCellStyle headerStyle;

    private CellStyle passStyle;

    private CellStyle failStyle;
 
    public ExcelWriter(String filePath) {

        this.filePath = filePath;

        workbook = new XSSFWorkbook();

        sheets = new HashMap<>();

        rowCounters = new HashMap<>();
 
        initializeStyles();

    }
 
    private void initializeStyles() {

        // Create the font for Headers

        XSSFFont headerFont = (XSSFFont) workbook.createFont();

        headerFont.setBold(true);
 
        // Create the cell style for Headers and set the background color and font

        headerStyle = (XSSFCellStyle) workbook.createCellStyle();

        headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 255, (byte) 182, (byte) 193}, null)); // Light Pink

        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        headerStyle.setFont(headerFont);

        // Create the font for PASS

        XSSFFont passFont = (XSSFFont) workbook.createFont();

        passFont.setColor(new XSSFColor(new byte[]{(byte) 0, (byte) 128, (byte) 0}, null)); // Green

        passFont.setBold(true);
 
        // Create the cell style for PASS and set the font

        passStyle = workbook.createCellStyle();

        passStyle.setFont(passFont);

        // Create the font for FAIL

        XSSFFont failFont = (XSSFFont) workbook.createFont();

        failFont.setColor(new XSSFColor(new byte[]{(byte) 255, (byte) 0, (byte) 0}, null)); // Red

        failFont.setBold(true);
 
        // Create the cell style for FAIL and set the font

        failStyle = workbook.createCellStyle();

        failStyle.setFont(failFont);

    }
 
    public void addSheet(String sheetName, String[] headers) {

        if (!sheets.containsKey(sheetName)) {

            Sheet sheet = workbook.createSheet(sheetName);

            sheets.put(sheetName, sheet);

            rowCounters.put(sheetName, 1);
 
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {

                Cell headerCell = headerRow.createCell(i);

                headerCell.setCellValue(headers[i]);

                headerCell.setCellStyle(headerStyle);

            }

        }

    }
 
    public void addCarWashServices(List<Map<String, Object>> carWashServices, String status, String timestamp) {

        addSheet("Car Wash Services", new String[]{"Service Name", "Rating", "Votes", "Status", "Timestamp"});

        Sheet sheet = sheets.get("Car Wash Services");

        if (sheet == null) return;
 
        int rowNum = rowCounters.get("Car Wash Services");

        for (Map<String, Object> service : carWashServices) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(service.get("name").toString());

            row.createCell(1).setCellValue((Double) service.get("rating"));

            row.createCell(2).setCellValue((Integer) service.get("votes"));

            Cell statusCell = row.createCell(3);

            statusCell.setCellValue(status);

            if (status.equalsIgnoreCase("Pass")) {

                statusCell.setCellStyle(passStyle);

            } else {

                statusCell.setCellStyle(failStyle);

            }

            row.createCell(4).setCellValue(timestamp);

        }

        rowCounters.put("Car Wash Services", rowNum);

    }
 
    public void addGymSubMenus(List<String> gymSubMenus, String status, String timestamp) {

        addSheet("Gym Submenus", new String[]{"Submenu", "Status", "Timestamp"});

        Sheet sheet = sheets.get("Gym Submenus");

        if (sheet == null) return;
 
        int rowNum = rowCounters.get("Gym Submenus");

        for (String submenu : gymSubMenus) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(submenu);

            Cell statusCell = row.createCell(1);

            statusCell.setCellValue(status);

            if (status.equalsIgnoreCase("Pass")) {

                statusCell.setCellStyle(passStyle);

            } else {

                statusCell.setCellStyle(failStyle);

            }

            row.createCell(2).setCellValue(timestamp);

        }

        rowCounters.put("Gym Submenus", rowNum);

    }
 
    public void closeReport() throws IOException {

        for (Sheet sheet : sheets.values()) {

            if (sheet.getRow(0) != null) {

                int columnCount = sheet.getRow(0).getLastCellNum();

                for (int i = 0; i < columnCount; i++) {

                    sheet.autoSizeColumn(i);

                }

            }

        }
 
        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {

            workbook.write(outputStream);

        }

        workbook.close();

    }
 
    /**

     * Writes car wash services and gym sub-menus to a single Excel file on separate sheets.

     * This method acts as a wrapper for the ExcelWriter functionality, providing a static

     * entry point for writing data to an Excel file.

     *

     * @param carWashServices A list of maps containing details for car wash services.

     * @param gymSubMenus     A list of strings representing gym sub-menu names.

     * @param filePath        The path to the Excel file to be created.

     */

    public static void writeSectionsToExcel(List<Map<String, Object>> carWashServices, List<String> gymSubMenus, String filePath) {

        ExcelWriter writer = new ExcelWriter(filePath);

        String timestamp = java.time.LocalDateTime.now().toString();

        String status = "Pass"; // You might want to change this based on test results

        try {

            // Add the Car Wash Services to the Excel file

            writer.addCarWashServices(carWashServices, status, timestamp);
 
            // Add the Gym Sub-menus to the Excel file

            writer.addGymSubMenus(gymSubMenus, status, timestamp);
 
            // Save and close the report

            writer.closeReport();

            System.out.println("Excel file created successfully at: " + filePath);

        } catch (IOException e) {

            System.err.println("Failed to write to Excel file: " + e.getMessage());

            e.printStackTrace();

        }

    }

}
 