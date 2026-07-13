package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.service.CommentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {
    CommentDto create(Long newsId, CommentDto dto, String username);
    CommentDto findById(Long id);
    Page<CommentDto> findByNewsId(Long newsId, Pageable pageable);
    CommentDto update(Long id, CommentDto dto);
    void delete(Long id);
}
