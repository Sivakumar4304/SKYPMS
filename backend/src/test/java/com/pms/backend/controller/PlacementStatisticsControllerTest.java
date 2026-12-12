package com.pms.backend.controller;

import com.pms.backend.dto.response.PlacementStatisticsResponse;
import com.pms.backend.service.PlacementStatisticsService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlacementStatisticsControllerTest {

    @Mock
    private PlacementStatisticsService placementStatisticsService;

    @InjectMocks
    private PlacementStatisticsController controller;

    @Test
    void getPlacementStatisticsTest() {
        PlacementStatisticsResponse response =
                mock(PlacementStatisticsResponse.class);

        when(placementStatisticsService.getPlacementStatistics())
                .thenReturn(response);

        assertEquals(response, controller.getPlacementStatistics());
    }
}