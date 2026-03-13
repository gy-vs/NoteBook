package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    
    private final StatsService statsService;
    
    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }
    
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(statsService.getOverview());
    }
    
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> categoryStats() {
        return Result.success(statsService.getCategoryStats());
    }
    
    @GetMapping("/tag")
    public Result<List<Map<String, Object>>> tagStats() {
        return Result.success(statsService.getTagStats());
    }
    
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statsService.getTrend(days));
    }
}
