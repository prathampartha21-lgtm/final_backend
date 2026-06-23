package com.libraryplus.penaltyservice.controller;

import com.libraryplus.penaltyservice.dto.PenaltyRequest;
import com.libraryplus.penaltyservice.service.PenaltyServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/penalty")
public class PenaltyController {

    @Autowired
    private PenaltyServiceImpl penaltyService;

    @PostMapping
    public String getPenalty(@RequestBody PenaltyRequest request) {

        LocalDate due = LocalDate.parse(request.dueDate());
        LocalDate returned = LocalDate.parse(request.returnDate());

        int penalty = penaltyService.calculatePenalty(due, returned);

        return "Penalty = ₹" + penalty;
    }
}
