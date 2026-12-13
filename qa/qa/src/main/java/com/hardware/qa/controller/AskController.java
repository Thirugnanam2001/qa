package com.hardware.qa.controller;

import com.hardware.qa.service.HardwareService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AskController {
    private final HardwareService service;
    public AskController(HardwareService s) { this.service = s; }

    @PostMapping("/ask")
    public Map<String,String> ask(@RequestBody Map<String,String> body) {
        return Map.of("answer", service.answer(body.getOrDefault("question","")));
    }
}