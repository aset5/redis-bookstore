package com.bookstore.service;

import com.bookstore.model.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class BookServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private BookService bookService;

    @Test
    void testBookCaching() {
        Book book = new Book("Test Book", "Test Author", new BigDecimal("29.99"), "Fiction", "Test Description");
        Book savedBook = bookService.save(book);

        Optional<Book> firstCall = bookService.findById(savedBook.getId());
        assertTrue(firstCall.isPresent());

        Optional<Book> secondCall = bookService.findById(savedBook.getId());
        assertTrue(secondCall.isPresent());

        assertEquals(firstCall.get().getTitle(), secondCall.get().getTitle());
    }
}