package com.libraryplus.catalogservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.libraryplus.catalogservice.entity.Book;
import com.libraryplus.catalogservice.repository.BookRepository;
import com.libraryplus.catalogservice.service.CatalogServiceImpl;

class CatalogServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private CatalogServiceImpl catalogService;

    public CatalogServiceImplTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddBook() {
        when(bookRepository.save(any(Book.class))).thenReturn(new Book("Clean Code"));

        String result = catalogService.addBook("Clean Code");

        assertEquals("Book added successfully", result);
    }

    @Test
    void testRemoveBook() {
        Book book = new Book("Clean Code");

        when(bookRepository.findByTitle("Clean Code"))
                .thenReturn(Optional.of(book));

        String result = catalogService.removeBook("Clean Code");

        assertEquals("Book removed successfully", result);
    }

    @Test
    void testGetBooks() {
        when(bookRepository.findAll())
                .thenReturn(List.of(
                        new Book("Clean Code"),
                        new Book("Effective Java")
                ));

        List<String> books = catalogService.getBooks();

        assertEquals(2, books.size());
    }
}