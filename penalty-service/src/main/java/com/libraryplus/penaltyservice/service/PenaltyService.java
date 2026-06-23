package com.libraryplus.penaltyservice.service;

import java.time.LocalDate;

public interface PenaltyService {
	int calculatePenalty(LocalDate dueDate, LocalDate returnDate);
}
