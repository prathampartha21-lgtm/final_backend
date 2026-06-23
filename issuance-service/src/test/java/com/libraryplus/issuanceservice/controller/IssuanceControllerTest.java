package com.libraryplus.issuanceservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.libraryplus.issuanceservice.dto.IssueBookRequest;
import com.libraryplus.issuanceservice.dto.ReturnBookRequest;
import com.libraryplus.issuanceservice.entity.Issuance;
import com.libraryplus.issuanceservice.service.IssuanceServiceImpl;

@ExtendWith(MockitoExtension.class)
class IssuanceControllerTest {

    @Mock
    private IssuanceServiceImpl issuanceService;

    @InjectMocks
    private IssuanceController issuanceController;

    @Test
    void issueBookDelegatesToService() {
        when(issuanceService.issueBook("reader@example.com", "Clean Code")).thenReturn("Book issued successfully");

        String response = issuanceController.issueBook(new IssueBookRequest("reader@example.com", "Clean Code"));

        assertEquals("Book issued successfully", response);
        verify(issuanceService).issueBook("reader@example.com", "Clean Code");
    }

    @Test
    void returnBookDelegatesToService() {
        when(issuanceService.returnBook("reader@example.com", "Clean Code", "2026-04-20"))
                .thenReturn("Book returned. Penalty = 0");

        String response = issuanceController.returnBook(new ReturnBookRequest("reader@example.com", "Clean Code", "2026-04-20"));

        assertEquals("Book returned. Penalty = 0", response);
        verify(issuanceService).returnBook("reader@example.com", "Clean Code", "2026-04-20");
    }

    @Test
    void getHistoryReturnsServiceData() {
        Issuance issuance = new Issuance();
        issuance.setEmail("reader@example.com");
        issuance.setBook("Clean Code");
        issuance.setIssueDate(LocalDate.of(2026, 4, 15));
        issuance.setStatus("ISSUED");

        when(issuanceService.getUserHistory("reader@example.com")).thenReturn(List.of(issuance));

        List<Issuance> history = issuanceController.getHistory("reader@example.com");

        assertEquals(1, history.size());
        assertEquals("Clean Code", history.get(0).getBook());
    }
}
