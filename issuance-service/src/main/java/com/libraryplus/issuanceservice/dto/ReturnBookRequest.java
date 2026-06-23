package com.libraryplus.issuanceservice.dto;

public record ReturnBookRequest(String email, String book, String dueDate) {
}
