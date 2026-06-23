package com.libraryplus.penaltyservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.libraryplus.penaltyservice.service.PenaltyServiceImpl;

class PenaltyServiceImplTest {

    private final PenaltyServiceImpl penaltyService = new PenaltyServiceImpl();

    @Test
    void testNoPenaltyOnSameDay() {
        LocalDate dueDate = LocalDate.of(2026, 4, 10);
        LocalDate returnDate = LocalDate.of(2026, 4, 10);

        int result = penaltyService.calculatePenalty(dueDate, returnDate);

        assertEquals(0, result);
    }

    @Test
    void testNoPenaltyBeforeDueDate() {
        LocalDate dueDate = LocalDate.of(2026, 4, 10);
        LocalDate returnDate = LocalDate.of(2026, 4, 8);

        int result = penaltyService.calculatePenalty(dueDate, returnDate);

        assertEquals(0, result);
    }

    @Test
    void testPenaltyAfterDueDate() {
        LocalDate dueDate = LocalDate.of(2026, 4, 1);
        LocalDate returnDate = LocalDate.of(2026, 4, 5);

        int result = penaltyService.calculatePenalty(dueDate, returnDate);

        // 4 days late × 10 = 40
        assertEquals(40, result);
    }
}