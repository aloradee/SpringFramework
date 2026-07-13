package com.example.springbootnewsportal.service.impl;

import com.example.springbootnewsportal.dto.service.CategoryDto;
import com.example.springbootnewsportal.entity.Category;
import com.example.springbootnewsportal.mapper.CategoryMapper;
import com.example.springbootnewsportal.repository.CategoryRepository;
import com.example.springbootnewsportal.service.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public CategoryDto create(CategoryDto dto) {
        if (categoryRepository.existsByName(dto.getName())) {
            throw new ValidationException("Category with this name already exists");
        }

        Category category = CategoryMapper.toEntity(dto);
        category.setCreatedAt(LocalDateTime.now());
        Category savedCategory = categoryRepository.save(category);
        return CategoryMapper.entityToDto(savedCategory);
    }

    @Override
    public CategoryDto findById(Long id) {
        return CategoryMapper.entityToDto(categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id)));
    }

    @Override
    public Page<CategoryDto> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable).map(CategoryMapper::entityToDto);
    }

    @Override
    public CategoryDto update(Long id, CategoryDto dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
        category.setName(dto.getName());
        category.setNews(dto.getNews());
        Category updatedCategory = categoryRepository.save(category);
        return CategoryMapper.entityToDto(updatedCategory);
    }

    @Override
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
        if (!category.getNews().isEmpty()) {
            throw new ValidationException("Cannot delete category that has news");
        }
        categoryRepository.delete(category);
    }
}
