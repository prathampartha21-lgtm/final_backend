package com.libraryplus.catalogservice.config;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;

import com.libraryplus.catalogservice.config.CatalogDataSeeder;
import com.libraryplus.catalogservice.service.CatalogServiceImpl;

class CatalogDataSeederTest {

    @Test
    void testSeedCatalogRuns() throws Exception {
        CatalogServiceImpl service = mock(CatalogServiceImpl.class);

        CatalogDataSeeder seeder = new CatalogDataSeeder();

        CommandLineRunner runner = seeder.seedCatalog(service);

        runner.run(); // simulate Spring Boot startup

        verify(service).seedBooks(anyList());
    }
}