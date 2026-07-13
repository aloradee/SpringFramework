package com.example.springbootnewsportal.controller;

import com.example.springbootnewsportal.aspect.OwnerCheck;
import com.example.springbootnewsportal.dto.request.CommentRequest;
import com.example.springbootnewsportal.dto.response.CommentResponse;
import com.example.springbootnewsportal.mapper.CommentMapper;
import com.example.springbootnewsportal.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news/{newsId}/comments")
@RequiredArgsConstructor
@Validated
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> create(
            @PathVariable Long newsId,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommentMapper.toResponse(
                        commentService.create(newsId, CommentMapper.requestToDto(request), userDetails.getUsername())));
    }

    @GetMapping
    public ResponseEntity<Page<CommentResponse>> getByNewsId(
            @PathVariable Long newsId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(commentService.findByNewsId(newsId, pageable).map(CommentMapper::toResponse));
    }

    @PutMapping("/{id}")
    @OwnerCheck(
            entityType = "comment",
            onlyOwner = true
    )
    public ResponseEntity<CommentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(CommentMapper.toResponse(commentService.update(id, CommentMapper.requestToDto(request))));
    }

    @DeleteMapping("/{id}")
    @OwnerCheck(
            entityType = "comment",
            allowedRoles = {"ROLE_ADMIN", "ROLE_MODERATOR"},
            onlyOwner = false
    )
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
