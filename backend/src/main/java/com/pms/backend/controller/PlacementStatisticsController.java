
package com.pms.backend.controller;

import com.pms.backend.dto.response.PlacementStatisticsResponse;
import com.pms.backend.service.PlacementStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics/placements")
@RequiredArgsConstructor
public class PlacementStatisticsController {

    private final PlacementStatisticsService placementStatisticsService;

    @GetMapping
    public PlacementStatisticsResponse getPlacementStatistics() {
        return placementStatisticsService.getPlacementStatistics();
    }
}
