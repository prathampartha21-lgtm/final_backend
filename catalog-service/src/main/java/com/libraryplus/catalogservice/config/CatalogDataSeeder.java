package com.libraryplus.catalogservice.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.libraryplus.catalogservice.service.CatalogServiceImpl;

@Configuration
public class CatalogDataSeeder {

    @Bean
    public CommandLineRunner seedCatalog(CatalogServiceImpl catalogService) {
        return args -> catalogService.seedBooks(List.of(
                "Clean Code",
                "Effective Java",
                "Head First Java",
                "Java: The Complete Reference",
                "Spring in Action",
                "Design Patterns",
                "Refactoring",
                "The Pragmatic Programmer",
                "Introduction to Algorithms",
                "Cracking the Coding Interview",
                "Database System Concepts",
                "Operating System Concepts",
                "Computer Networks",
                "Microservices Patterns",
                "Domain-Driven Design",
                "You Don't Know JS Yet",
                "Eloquent JavaScript",
                "The Clean Coder",
                "Code Complete",
                "Structure and Interpretation of Computer Programs"
        ));
    }
}
