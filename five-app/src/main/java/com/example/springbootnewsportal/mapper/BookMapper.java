package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.book.BookRequest;
import com.example.springbootnewsportal.dto.book.BookResponse;
import com.example.springbootnewsportal.entity.Book;
import com.example.springbootnewsportal.entity.Category;

public class BookMapper {

    public static Book toEntity(BookRequest request, Category category) {
        return request == null ? null : Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .publicationYear(request.getPublicationYear())
                .isbn(request.getIsbn())
                .category(category)
                .build();
    }

    public static BookResponse toResponse(Book book) {
        return book == null ? null : BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publicationYear(book.getPublicationYear())
                .isbn(book.getIsbn())
                .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

    public static void updateEntity(Book book, BookRequest request, Category category) {
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublicationYear(request.getPublicationYear());
        book.setIsbn(request.getIsbn());
        book.setCategory(category);
    }
}
