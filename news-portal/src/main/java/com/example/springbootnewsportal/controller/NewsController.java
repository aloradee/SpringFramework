package com.example.springbootnewsportal.controller;

import com.example.springbootnewsportal.aspect.OwnerCheck;
import com.example.springbootnewsportal.dto.request.NewsRequest;
import com.example.springbootnewsportal.dto.response.NewsResponse;
import com.example.springbootnewsportal.dto.response.NewsWithCommentsResponse;
import com.example.springbootnewsportal.mapper.NewsMapper;
import com.example.springbootnewsportal.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
@Validated
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    public ResponseEntity<Page<NewsResponse>> getAll(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String title,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(newsService.findAll(categoryId, authorId, title, pageable).map(NewsMapper::toResponse));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NewsWithCommentsResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(NewsMapper.toResponseWithComments(newsService.findByIdWithComments(id)));
    }

    @PostMapping
    public ResponseEntity<NewsResponse> create(
            @Valid @RequestBody NewsRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NewsMapper.toResponse(newsService.create(NewsMapper.requestToDto(request), userDetails.getUsername())));
    }

    @PutMapping("/{id}")
    @OwnerCheck(
            entityType = "news",
            allowedRoles = {"ROLE_ADMIN", "ROLE_MODERATOR"},
            onlyOwner = true
    )
    public ResponseEntity<NewsResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(NewsMapper.toResponse(newsService.update(id, NewsMapper.requestToDto(request))));
    }

    @DeleteMapping("/{id}")
    @OwnerCheck(
            entityType = "news",
            allowedRoles = {"ROLE_ADMIN", "ROLE_MODERATOR"},
            onlyOwner = false
    )
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        newsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
