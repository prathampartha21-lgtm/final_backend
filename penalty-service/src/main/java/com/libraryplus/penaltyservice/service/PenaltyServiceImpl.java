package com.libraryplus.penaltyservice.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class PenaltyServiceImpl implements PenaltyService {

    private static final int FINE_PER_DAY = 10;

    public int calculatePenalty(LocalDate dueDate, LocalDate returnDate) {

        if (returnDate.isBefore(dueDate) || returnDate.isEqual(dueDate)) {
            return 0;
        }

        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);

        return (int) daysLate * FINE_PER_DAY;
    }
}