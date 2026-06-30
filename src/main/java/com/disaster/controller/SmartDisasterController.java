package com.disaster.controller;

import com.disaster.dto.ExternalDisasterDTO;
import com.disaster.service.DisasterAggregatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SmartDisasterController {

    @Autowired
    private DisasterAggregatorService disasterAggregatorService;

    @GetMapping("/smart-disasters")
    public List<ExternalDisasterDTO> getSmartDisasters(){

        return disasterAggregatorService.getCombinedDisasters();
    }
}