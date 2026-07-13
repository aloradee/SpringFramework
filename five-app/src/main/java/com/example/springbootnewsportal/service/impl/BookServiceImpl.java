package com.example.springbootnewsportal.service.impl;

import com.example.springbootnewsportal.dto.book.BookRequest;
import com.example.springbootnewsportal.dto.book.BookResponse;
import com.example.springbootnewsportal.entity.Book;
import com.example.springbootnewsportal.entity.Category;
import com.example.springbootnewsportal.mapper.BookMapper;
import com.example.springbootnewsportal.repository.BookRepository;
import com.example.springbootnewsportal.repository.CategoryRepository;
import com.example.springbootnewsportal.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@CacheConfig(cacheNames = {"booksCache", "categoryBooksCache"})
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Cacheable(value = "booksCache", key = "#title + ':' + #author")
    @Transactional(readOnly = true)
    public BookResponse findBookByTitleAndAuthor(String title, String author) {
        log.info("Fetching book from database: title='{}', author='{}'", title, author);

        Book book = bookRepository.findByTitleAndAuthor(title, author)
                .orElseThrow(() -> new RuntimeException(
                        String.format("Book not found with title '%s' and author '%s'", title, author)
                ));

        return BookMapper.toResponse(book);
    }

    @Override
    @Cacheable(value = "categoryBooksCache", key = "#categoryName")
    @Transactional(readOnly = true)
    public List<BookResponse> findBooksByCategoryName(String categoryName) {
        log.info("Fetching books by category from database: category='{}'", categoryName);

        List<Book> books = bookRepository.findByCategoryName(categoryName);

        return books.stream()
                .map(BookMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "booksCache", key = "#request.title + ':' + #request.author"),
            @CacheEvict(value = "categoryBooksCache", key = "#request.categoryName")
    })
    public BookResponse createBook(BookRequest request) {
        log.info("Creating new book: {}", request.getTitle());

        if (bookRepository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())) {
            throw new RuntimeException(
                    String.format("Book already exists with title '%s' and author '%s'",
                            request.getTitle(), request.getAuthor())
            );
        }

        Category category = categoryRepository.findByName(request.getCategoryName())
                .orElseGet(() -> {
                    Category newCategory = new Category(request.getCategoryName());
                    return categoryRepository.save(newCategory);
                });

        Book book = BookMapper.toEntity(request, category);
        Book savedBook = bookRepository.save(book);

        log.info("Book created successfully with ID: {}", savedBook.getId());
        return BookMapper.toResponse(savedBook);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        log.info("Updating book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        String.format("Book not found with ID: %d", id)
                ));

        String oldTitle = book.getTitle();
        String oldAuthor = book.getAuthor();
        String oldCategoryName = book.getCategory() != null ?
                book.getCategory().getName() : null;

        String newCategoryName = request.getCategoryName();

        Category category = categoryRepository.findByName(newCategoryName)
                .orElseGet(() -> {
                    Category newCategory = new Category(newCategoryName);
                    return categoryRepository.save(newCategory);
                });

        BookMapper.updateEntity(book, request, category);
        Book updatedBook = bookRepository.save(book);

        evictBookCache(oldTitle, oldAuthor);
        evictBookCache(updatedBook.getTitle(), updatedBook.getAuthor());
        evictCategoryCache(oldCategoryName);
        evictCategoryCache(newCategoryName);

        log.info("Book updated successfully with ID: {}", updatedBook.getId());
        return BookMapper.toResponse(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        String.format("Book not found with ID: %d", id)
                ));

        String bookTitle = book.getTitle();
        String bookAuthor = book.getAuthor();
        String categoryName = book.getCategory() != null ?
                book.getCategory().getName() : null;

        bookRepository.delete(book);

        evictBookCache(bookTitle, bookAuthor);
        evictCategoryCache(categoryName);

        log.info("Book '{}' by '{}' from category '{}' deleted successfully with ID: {}",
                bookTitle, bookAuthor, categoryName, id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        log.info("Fetching all books from database");

        return bookRepository.findAll().stream()
                .map(BookMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        log.info("Fetching book by ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        String.format("Book not found with ID: %d", id)
                ));

        return BookMapper.toResponse(book);
    }

    @CacheEvict(value = "booksCache", key = "#title + ':' + #author")
    public void evictBookCache(String title, String author) {
        log.debug("Evicting book cache for: {}:{}", title, author);
    }

    @CacheEvict(value = "categoryBooksCache", key = "#categoryName")
    public void evictCategoryCache(String categoryName) {
        if (categoryName != null) {
            log.debug("Evicting category cache for: {}", categoryName);
        }
    }
}
