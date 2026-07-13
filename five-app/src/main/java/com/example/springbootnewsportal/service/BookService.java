package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.book.BookRequest;
import com.example.springbootnewsportal.dto.book.BookResponse;

import java.util.List;

public interface BookService {

    BookResponse findBookByTitleAndAuthor(String title, String author);

    List<BookResponse> findBooksByCategoryName(String categoryName);

    BookResponse createBook(BookRequest request);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    List<BookResponse> getAllBooks();

    BookResponse getBookById(Long id);
}
