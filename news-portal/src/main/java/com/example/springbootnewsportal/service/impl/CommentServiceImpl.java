package com.example.springbootnewsportal.service.impl;

import com.example.springbootnewsportal.dto.service.CommentDto;
import com.example.springbootnewsportal.entity.Comment;
import com.example.springbootnewsportal.entity.News;
import com.example.springbootnewsportal.entity.User;
import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.mapper.CommentMapper;
import com.example.springbootnewsportal.repository.CommentRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.repository.UserRepository;
import com.example.springbootnewsportal.service.CommentService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    @Override
    public CommentDto update(Long id, CommentDto dto) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + id));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            User currentUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            boolean isOwner = comment.getAuthor().getId().equals(currentUser.getId());
            boolean isAdmin = currentUser.getRoles().contains("ROLE_ADMIN");
            boolean isModerator = currentUser.getRoles().contains("ROLE_MODERATOR");

            if (!isOwner && !isAdmin && !isModerator) {
                throw new ForbiddenException("You can only update your own comments");
            }
        }

        comment.setContent(dto.getContent());
        Comment updatedComment = commentRepository.save(comment);
        return CommentMapper.entityToDto(updatedComment);
    }

    @Override
    public CommentDto create(Long newsId, CommentDto dto, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new EntityNotFoundException("News not found"));

        Comment comment = new Comment();
        comment.setContent(dto.getContent());
        comment.setAuthor(author);
        comment.setNews(news);
        comment.setCreatedAt(LocalDateTime.now());

        Comment createdComment = commentRepository.save(comment);
        return CommentMapper.entityToDto(createdComment);
    }

    @Override
    public CommentDto findById(Long id) {
        return CommentMapper.entityToDto(commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + id)));
    }

    @Override
    public Page<CommentDto> findByNewsId(Long newsId, Pageable pageable) {
        return commentRepository.findByNewsId(newsId, pageable).map(CommentMapper::entityToDto);
    }

    @Override
    public void delete(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + id));
        commentRepository.delete(comment);
    }
}
