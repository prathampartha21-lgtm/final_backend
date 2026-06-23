package com.libraryplus.catalogservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libraryplus.catalogservice.entity.Book;
import com.libraryplus.catalogservice.repository.BookRepository;

@Service
public class CatalogServiceImpl implements CatalogService {

    private final BookRepository bookRepository;

    public CatalogServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public String addBook(String title) {
        bookRepository.save(new Book(title));
        return "Book added successfully";
    }

    public String removeBook(String title) {
        Book book = bookRepository.findByTitle(title)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        bookRepository.delete(book);
        return "Book removed successfully";
    }

    public List<String> getBooks() {
        return bookRepository.findAll().stream()
                .map(Book::getTitle)
                .toList();
    }

    public void seedBooks(List<String> titles) {
        if (bookRepository.count() > 0) {
            return;
        }

        List<Book> books = titles.stream()
                .map(Book::new)
                .toList();
        bookRepository.saveAll(books);
    }
}
