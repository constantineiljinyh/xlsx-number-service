package com.example.xlsxnumberservice.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.PriorityQueue;

@Service
public class XlsxNumberFinder {

    private static final Logger log = LoggerFactory.getLogger(XlsxNumberFinder.class);

    public int findNthMinimum(Path xlsxPath, int n) {
        long startTime = System.nanoTime();

        if (n <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "N должно быть положительным.");
        }
        if (xlsxPath == null || !Files.exists(xlsxPath)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл не найден: " + xlsxPath);
        }

        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        int totalValid = 0;

        try (FileInputStream fis = new FileInputStream(xlsxPath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {

            DataFormatter fmt = new DataFormatter();

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                if (sheet == null) continue;

                for (Row row : sheet) {
                    if (row == null) continue;
                    Cell cell = row.getCell(0);
                    if (cell == null) continue;

                    String raw = fmt.formatCellValue(cell).trim();
                    if (raw.isEmpty()) continue;

                    int value;
                    try {
                        value = Integer.parseInt(raw);
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    totalValid++;
                    if (maxHeap.size() < n) {
                        maxHeap.offer(value);
                    } else if (value < maxHeap.peek()) {
                        maxHeap.poll();
                        maxHeap.offer(value);
                    }
                }
            }

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Ошибка чтения XLSX: " + e.getMessage(), e);
        }

        if (totalValid < n) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "В файле найдено всего " + totalValid + " целых значений, что меньше N=" + n);
        }

        int result = maxHeap.peek();
        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        log.info("Файл: {}, валидных чисел: {}, время чтения: {} мс, N={}, результат: {}",
                xlsxPath.getFileName(), totalValid, durationMs, n, result);

        return result;
    }
}