package com.libraryplus.issuanceservice.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.libraryplus.issuanceservice.entity.Issuance;

class IssuanceTest {

    @Test
    void testEntity() {
        Issuance issuance = new Issuance("Clean Code", "Pratham");

        assertEquals("Clean Code", issuance.getBookName());
        assertEquals("Pratham", issuance.getUserName());
    }
}