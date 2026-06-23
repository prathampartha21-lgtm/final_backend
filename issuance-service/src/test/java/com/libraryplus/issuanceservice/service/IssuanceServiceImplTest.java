package com.libraryplus.issuanceservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.libraryplus.issuanceservice.client.NotificationClient;
import com.libraryplus.issuanceservice.client.PenaltyClient;
import com.libraryplus.issuanceservice.client.UserClient;
import com.libraryplus.issuanceservice.dto.NotificationIssueRequest;
import com.libraryplus.issuanceservice.dto.NotificationReturnRequest;
import com.libraryplus.issuanceservice.dto.PenaltyRequest;
import com.libraryplus.issuanceservice.dto.User;
import com.libraryplus.issuanceservice.entity.Issuance;
import com.libraryplus.issuanceservice.repository.IssuanceRepository;

@ExtendWith(MockitoExtension.class)
class IssuanceServiceImplTest {

    @Mock
    private UserClient userClient;

    @Mock
    private PenaltyClient penaltyClient;

    @Mock
    private IssuanceRepository issuanceRepository;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private IssuanceServiceImpl issuanceService;

    @Test
    void issueBookSetsDueDateToFifteenDaysAfterIssueDate() {
        when(userClient.getUserByEmail("reader@example.com")).thenReturn(new User());

        issuanceService.issueBook("reader@example.com", "Clean Code");

        ArgumentCaptor<Issuance> issuanceCaptor = ArgumentCaptor.forClass(Issuance.class);
        verify(issuanceRepository).save(issuanceCaptor.capture());

        Issuance savedIssuance = issuanceCaptor.getValue();
        assertEquals(LocalDate.now(), savedIssuance.getIssueDate());
        assertEquals(LocalDate.now().plusDays(15), savedIssuance.getDueDate());
        verify(notificationClient).sendIssue(new NotificationIssueRequest("reader@example.com", "Clean Code"));
    }

    @Test
    void returnBookSendsPenaltyToNotificationWhenPenaltyServiceReturnsAmount() {
        Issuance issuance = new Issuance();
        issuance.setEmail("reader@example.com");
        issuance.setBook("Clean Code");
        issuance.setStatus("ISSUED");

        when(userClient.getUserByEmail("reader@example.com")).thenReturn(new User());
        when(issuanceRepository.findByEmail("reader@example.com")).thenReturn(List.of(issuance));
        when(penaltyClient.getPenalty(any(PenaltyRequest.class))).thenReturn("Penalty = 20");

        issuanceService.returnBook("reader@example.com", "Clean Code", "2026-04-20");

        verify(notificationClient).sendReturn(new NotificationReturnRequest("reader@example.com", "Clean Code", "Penalty = 20"));
    }
}
