package com.example.springbootnewsportal.dto.book;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private Integer publicationYear;
    private String isbn;
    private String categoryName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
