package com.libraryplus.catalogservice.service;

import java.util.List;

public interface CatalogService {
    String addBook(String title);
    String removeBook(String title);
    List<String> getBooks();
    void seedBooks(List<String> titles);
}
