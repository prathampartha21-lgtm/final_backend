package com.libraryplus.issuanceservice.service;

import java.util.List;

import com.libraryplus.issuanceservice.entity.Issuance;

public interface IssuanceService {
    String issueBook(String email, String book);
    String returnBook(String email, String book, String dueDate);
    List<Issuance> getUserHistory(String email);
}