package com.example.qakb.controller;

import com.example.qakb.common.Result;
import com.example.qakb.dto.QaRequest;
import com.example.qakb.service.QaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/qa")
@RequiredArgsConstructor
public class QaController {

    private final QaService qaService;

    @PostMapping("/ask")
    public Result<Map<String, Object>> askQuestion(@Valid @RequestBody QaRequest request) {
        try {
            Map<String, Object> result = qaService.askQuestion(
                    request.getQuestion(), 
                    request.getTopK()
            );
            return Result.success(result);
        } catch (Exception e) {
            log.error("问答处理失败", e);
            return Result.error("问答处理失败: " + e.getMessage());
        }
    }

    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("服务正常运行");
    }
}
