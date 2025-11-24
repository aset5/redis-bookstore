package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@CacheConfig(cacheNames = "books")
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final RedisService redisService;

    public BookService(BookRepository bookRepository, RedisService redisService) {
        this.bookRepository = bookRepository;
        this.redisService = redisService;
    }

    @Cacheable(key = "#id")
    @Transactional(readOnly = true)
    public Optional<Book> findById(Long id) {
        logger.info("Fetching book from database with id: {}", id);
        Optional<Book> book = bookRepository.findById(id);
        book.ifPresent(b -> {
            b.incrementViewCount();
            bookRepository.save(b);
            updatePopularBooksCache();
        });
        return book;
    }

    @Transactional
    public Book save(Book book) {
        Book savedBook = bookRepository.save(book);
        updatePopularBooksCache();
        return savedBook;
    }

    @CachePut(key = "#book.id")
    @Transactional
    public Book update(Book book) {
        Book updatedBook = bookRepository.save(book);
        updatePopularBooksCache();
        return updatedBook;
    }

    @CacheEvict(key = "#id")
    @Transactional
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
        updatePopularBooksCache();
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Book> findPopularBooks() {
        String cacheKey = "popular:books";

        List<Book> cachedBooks = (List<Book>) redisService.getValue(cacheKey);
        if (cachedBooks != null) {
            logger.info("Retrieved popular books from cache");
            return cachedBooks;
        }

        logger.info("Fetching popular books from database");
        List<Book> popularBooks = bookRepository.findTop10ByOrderByViewCountDesc();
        redisService.setValue(cacheKey, popularBooks, 5, TimeUnit.MINUTES);

        return popularBooks;
    }

    private void updatePopularBooksCache() {
        String cacheKey = "popular:books";
        List<Book> popularBooks = bookRepository.findTop10ByOrderByViewCountDesc();
        redisService.setValue(cacheKey, popularBooks, 5, TimeUnit.MINUTES);
        logger.info("Updated popular books cache");
    }
}