package com.example.demo.controller;

import com.example.demo.service.AngelOneService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trading")
@CrossOrigin(origins = "http://localhost:4200")
public class TradingController {

    @Autowired
    private AngelOneService angelOneService;

    @GetMapping("/login")
     public Map<String, Object> login(@RequestParam String clientCode) {
        return angelOneService.login(clientCode);
    }
}