package com.libraryplus.penaltyservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.libraryplus.penaltyservice.dto.PenaltyRequest;
import com.libraryplus.penaltyservice.service.PenaltyServiceImpl;

@ExtendWith(MockitoExtension.class)
class PenaltyControllerTest {

    @Mock
    private PenaltyServiceImpl penaltyService;

    @InjectMocks
    private PenaltyController penaltyController;

    @Test
    void getPenaltyUsesServiceCalculation() {
        when(penaltyService.calculatePenalty(LocalDate.of(2026, 4, 10), LocalDate.of(2026, 4, 12))).thenReturn(20);

        String response = penaltyController.getPenalty(new PenaltyRequest("2026-04-10", "2026-04-12"));

        assertTrue(response.startsWith("Penalty = "));
        assertTrue(response.endsWith("20"));
        verify(penaltyService).calculatePenalty(LocalDate.of(2026, 4, 10), LocalDate.of(2026, 4, 12));
    }
}
