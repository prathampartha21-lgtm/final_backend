package com.libraryplus.catalogservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.libraryplus.catalogservice.dto.BookRequest;
import com.libraryplus.catalogservice.service.CatalogServiceImpl;

@ExtendWith(MockitoExtension.class)
class CatalogControllerTest {

    @Mock
    private CatalogServiceImpl catalogService;

    @InjectMocks
    private CatalogController catalogController;

    @Test
    void addBookDelegatesToService() {

        BookRequest request = new BookRequest("Clean Code");

        when(catalogService.addBook("Clean Code"))
                .thenReturn("Book added successfully");

        String response = catalogController.addBook(request);

        assertEquals("Book added successfully", response);

        verify(catalogService).addBook("Clean Code");
    }

    @Test
    void removeBookDelegatesToService() {

        BookRequest request = new BookRequest("Clean Code");

        when(catalogService.removeBook("Clean Code"))
                .thenReturn("Book removed successfully");

        String response = catalogController.removeBook(request);

        assertEquals("Book removed successfully", response);

        verify(catalogService).removeBook("Clean Code");
    }

    @Test
    void getBooksReturnsServiceData() {

        when(catalogService.getBooks())
                .thenReturn(List.of("Clean Code", "Effective Java"));

        List<String> books = catalogController.getBooks();

        assertEquals(List.of("Clean Code", "Effective Java"), books);
    }
}