package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.service.NewsDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NewsService {
    Page<NewsDto> findAll(Long categoryId, Long authorId, String title, Pageable pageable);
    NewsDto findById(Long id);
    NewsDto findByIdWithComments(Long id);
    NewsDto create(NewsDto dto, String username);
    NewsDto update(Long id, NewsDto request);
    void delete(Long id);
}
