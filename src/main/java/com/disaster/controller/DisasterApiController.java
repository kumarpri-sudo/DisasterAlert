package com.disaster.controller;

import com.disaster.dto.DisasterDTO;
import com.disaster.service.DisasterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DisasterApiController {

    private final DisasterService disasterService;

    public DisasterApiController(DisasterService disasterService) {
        this.disasterService = disasterService;
    }

    @GetMapping("/disasters")
    public List<DisasterDTO> getDisastersForMap() {

        List<DisasterDTO> list = disasterService.getDisastersForMap();

        System.out.println("API /api/disasters SIZE = " + list.size());

        return list;   // 🔥 THIS MUST RETURN JSON
    }
}
