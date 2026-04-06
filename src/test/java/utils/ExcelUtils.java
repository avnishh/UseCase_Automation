package utils;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelUtils {
    public static List<String[]> readSheet(String path, int sheetIndex) throws IOException {
        File f = new File(path);
        if (!f.exists()) {
            // try CSV fallback
            File csv = new File(f.getParentFile(), "practice_form.csv");
            if (csv.exists()) return readCsv(csv.getAbsolutePath());
            throw new FileNotFoundException("Neither xlsx nor csv found for path: " + path);
        }

        List<String[]> rows = new ArrayList<>();
        try (InputStream is = new FileInputStream(path); Workbook wb = new XSSFWorkbook(is)) {
            Sheet sheet = wb.getSheetAt(sheetIndex);
            Iterator<Row> it = sheet.iterator();
            boolean first = true;
            while (it.hasNext()) {
                Row row = it.next();
                // skip header
                if (first) { first = false; continue; }
                int last = row.getLastCellNum();
                String[] data = new String[last];
                for (int i = 0; i < last; i++) {
                    if (row.getCell(i) != null) data[i] = row.getCell(i).toString();
                    else data[i] = "";
                }
                rows.add(data);
            }
        }
        return rows;
    }

    private static List<String[]> readCsv(String path) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                String[] cols = line.split(",");
                for (int i = 0; i < cols.length; i++) cols[i] = cols[i].trim();
                rows.add(cols);
            }
        }
        return rows;
    }
}