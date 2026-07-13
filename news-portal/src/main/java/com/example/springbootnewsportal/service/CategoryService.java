package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.service.CategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {
    CategoryDto create(CategoryDto dto);
    CategoryDto findById(Long id);
    Page<CategoryDto> findAll(Pageable pageable);
    CategoryDto update(Long id, CategoryDto dto);
    void delete(Long id);
}
