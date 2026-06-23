package com.libraryplus.issuanceservice.controller;

import com.libraryplus.issuanceservice.dto.IssueBookRequest;
import com.libraryplus.issuanceservice.dto.ReturnBookRequest;
import com.libraryplus.issuanceservice.entity.Issuance;
import com.libraryplus.issuanceservice.service.IssuanceServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/issuance")
public class IssuanceController {

    @Autowired
    private IssuanceServiceImpl issuanceService;

    @PostMapping("/issue")
    public String issueBook(@RequestBody IssueBookRequest request) {

        return issuanceService.issueBook(request.email(), request.book());
    }

    @PostMapping("/return")
    public String returnBook(@RequestBody ReturnBookRequest request) {

        return issuanceService.returnBook(request.email(), request.book(), request.dueDate());
    }

    // 🔥 NEW API
    @GetMapping("/history/{email}")
    public List<Issuance> getHistory(@PathVariable String email) {
        return issuanceService.getUserHistory(email);
    }
}
