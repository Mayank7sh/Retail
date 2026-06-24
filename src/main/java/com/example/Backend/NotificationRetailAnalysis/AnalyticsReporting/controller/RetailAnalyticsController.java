package com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.controller;
import com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.model.RetailAnalytics;
import com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.service.RetailAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
public class RetailAnalyticsController {
    @Autowired
    private RetailAnalyticsService service;

    @GetMapping("generateReport")
    @PreAuthorize("hasAnyRole('Ops','Admin')")
    public RetailAnalytics  generateReport(@RequestParam String scope,@RequestParam(required = false) String name){
        return service.generateReport(scope,name);
    }
}
