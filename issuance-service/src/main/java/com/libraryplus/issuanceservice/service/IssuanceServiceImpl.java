package com.libraryplus.issuanceservice.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.libraryplus.issuanceservice.client.NotificationClient;
import com.libraryplus.issuanceservice.client.PenaltyClient;
import com.libraryplus.issuanceservice.client.UserClient;
import com.libraryplus.issuanceservice.dto.NotificationIssueRequest;
import com.libraryplus.issuanceservice.dto.NotificationReturnRequest;
import com.libraryplus.issuanceservice.dto.PenaltyRequest;
import com.libraryplus.issuanceservice.entity.Issuance;
import com.libraryplus.issuanceservice.repository.IssuanceRepository;

@Service
public class IssuanceServiceImpl implements IssuanceService {

    @Autowired
    private UserClient userClient;

    @Autowired
    private PenaltyClient penaltyClient;

    @Autowired
    private IssuanceRepository issuanceRepository;
    
    @Autowired
    private NotificationClient notificationClient;

    public String issueBook(String email, String book) {

        // 🔥 Validate user
        Object user = userClient.getUserByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Issuance issuance = new Issuance();
        issuance.setEmail(email);
        issuance.setBook(book);
        issuance.setIssueDate(LocalDate.now());
        issuance.setDueDate(LocalDate.now().plusDays(15));
        issuance.setStatus("ISSUED");

        issuanceRepository.save(issuance);
        
        notificationClient.sendIssue(new NotificationIssueRequest(email, book));

        return "Book issued successfully";
    }

    public String returnBook(String email, String book, String dueDate) {

        // 🔥 Validate user
        Object user = userClient.getUserByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // 🔥 Find record
        List<Issuance> records = issuanceRepository.findByEmail(email);

        Issuance issuance = records.stream()
                .filter(i -> i.getBook().equals(book) && i.getStatus().equals("ISSUED"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active issuance found"));

        issuance.setReturnDate(LocalDate.now());
        issuance.setStatus("RETURNED");

        issuanceRepository.save(issuance);

        // 🔥 Call penalty service
        String penalty = penaltyClient.getPenalty(new PenaltyRequest(dueDate, LocalDate.now().toString()));
        
        notificationClient.sendReturn(new NotificationReturnRequest(email, book, penalty));
   
        return "Book returned. " + penalty;
    }

    public List<Issuance> getUserHistory(String email) {
        return issuanceRepository.findByEmail(email);
    }
}
