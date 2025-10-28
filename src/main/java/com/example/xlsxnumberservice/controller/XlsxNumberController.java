package com.example.xlsxnumberservice.controller;

import com.example.xlsxnumberservice.service.XlsxNumberFinder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;

@RestController
@RequestMapping("/api")
public class XlsxNumberController {

    private final XlsxNumberFinder finder;

    public XlsxNumberController(XlsxNumberFinder finder) {
        this.finder = finder;
    }

    @Operation(
            summary = "Вернуть N-е минимальное число из XLSX",
            description = """
            Принимает локальный путь к XLSX-файлу и число N.
            Читает первый столбец (A) на каждом листе и возвращает N-е минимальное целое значение.
            Нечисловые/пустые ячейки пропускаются.
            """,
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успех"),
                    @ApiResponse(responseCode = "400", description = "Ошибочный ввод", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка", content = @Content)
            }
    )
    @GetMapping(value = "/nth-min", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> getNthMin(
            @Parameter(description = "Путь к локальному XLSX-файлу", required = true, example = "/tmp/data.xlsx")
            @RequestParam("path") String path,
            @Parameter(description = "Позиция N (начиная с 1)", required = true, example = "5")
            @RequestParam("n") @Min(1) int n
    ) {
        int result = finder.findNthMinimum(Path.of(path), n);
        return ResponseEntity.ok(result);
    }
}