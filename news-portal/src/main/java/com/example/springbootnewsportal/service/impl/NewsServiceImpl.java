package com.example.springbootnewsportal.service.impl;

import com.example.springbootnewsportal.dto.service.NewsDto;
import com.example.springbootnewsportal.entity.Category;
import com.example.springbootnewsportal.entity.News;
import com.example.springbootnewsportal.entity.User;
import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.mapper.NewsMapper;
import com.example.springbootnewsportal.repository.CategoryRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.repository.NewsSpecification;
import com.example.springbootnewsportal.repository.UserRepository;
import com.example.springbootnewsportal.service.NewsService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public NewsDto update(Long id, NewsDto dto) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("News with id " + id + " not found"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            User currentUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            boolean isOwner = news.getAuthor().getId().equals(currentUser.getId());
            boolean isAdmin = currentUser.getRoles().contains("ROLE_ADMIN");
            boolean isModerator = currentUser.getRoles().contains("ROLE_MODERATOR");

            if (!isOwner && !isAdmin && !isModerator) {
                throw new ForbiddenException("You can only update your own news");
            }
        }

        if (dto.getTitle() != null) {
            news.setTitle(dto.getTitle());
        }

        if (dto.getContent() != null) {
            news.setContent(dto.getContent());
        }

        if (dto.getCategory() != null && dto.getCategory().getId() != null) {
            Category category = categoryRepository.findById(dto.getCategory().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found"));
            news.setCategory(category);
        }

        News updatedNews = newsRepository.save(news);
        return NewsMapper.entityToDto(updatedNews);
    }

    @Override
    public Page<NewsDto> findAll(Long categoryId, Long authorId, String title, Pageable pageable) {
        Specification<News> spec = Specification
                .where(NewsSpecification.hasCategory(categoryId))
                .and(NewsSpecification.hasAuthor(authorId))
                .and(NewsSpecification.titleContains(title));
        return newsRepository.findAll(spec, pageable).map(NewsMapper::entityToDto);
    }

    @Override
    public NewsDto findById(Long id) {
        return NewsMapper.entityToDto(newsRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new EntityNotFoundException("News not found with id: " + id)));
    }

    @Override
    public NewsDto findByIdWithComments(Long id) {
        return NewsMapper.entityToDto(newsRepository.findByIdWithComments(id)
                .orElseThrow(() -> new EntityNotFoundException("News not found with id: " + id)));
    }

    @Override
    public NewsDto create(NewsDto dto, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Category category = categoryRepository.findById(dto.getCategory().getId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        News news = NewsMapper.toEntity(dto);
        news.setAuthor(author);
        news.setCategory(category);
        News createdNews = newsRepository.save(news);
        return NewsMapper.entityToDto(createdNews);
    }

    @Override
    public void delete(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("News not found"));
        newsRepository.delete(news);
    }
}
