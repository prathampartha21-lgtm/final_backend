package com.libraryplus.catalogservice.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libraryplus.catalogservice.dto.BookRequest;
import com.libraryplus.catalogservice.service.CatalogServiceImpl;

@RestController
@RequestMapping("/books")
public class CatalogController {

    private final CatalogServiceImpl catalogService;

    public CatalogController(CatalogServiceImpl catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping
    public String addBook(@RequestBody BookRequest request) {
        return catalogService.addBook(request.book());
    }

    @DeleteMapping
    public String removeBook(@RequestBody BookRequest request) {
        return catalogService.removeBook(request.book());
    }

    @GetMapping
    public List<String> getBooks() {
        return catalogService.getBooks();
    }
}
