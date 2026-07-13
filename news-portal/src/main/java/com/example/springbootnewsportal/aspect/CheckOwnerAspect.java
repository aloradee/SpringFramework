package com.example.springbootnewsportal.aspect;

import com.example.springbootnewsportal.entity.Comment;
import com.example.springbootnewsportal.entity.News;
import com.example.springbootnewsportal.entity.User;
import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.mapper.CommentMapper;
import com.example.springbootnewsportal.mapper.NewsMapper;
import com.example.springbootnewsportal.mapper.UserMapper;
import com.example.springbootnewsportal.service.CommentService;
import com.example.springbootnewsportal.service.NewsService;
import com.example.springbootnewsportal.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class CheckOwnerAspect {

    private final NewsService newsService;
    private final CommentService commentService;
    private final UserService userService;

    @Before("@annotation(ownerCheck)")
    public void checkOwner(JoinPoint joinPoint, OwnerCheck ownerCheck) {
        HttpServletRequest request = getCurrentRequest();
        Long entityId = extractEntityId(request, ownerCheck.idParam());
        String currentUsername = getCurrentUsername();

        if ("news".equals(ownerCheck.entityType())) {
            checkNewsOwner(entityId, currentUsername);
        } else if ("comment".equals(ownerCheck.entityType())) {
            checkCommentOwner(entityId, currentUsername);
        }
    }

    private void checkNewsOwner(Long newsId, String username) {
        News news = NewsMapper.toEntity(newsService.findById(newsId));
        User currentUser = UserMapper.toEntity(userService.findByUsername(username));

        if (!news.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not the owner of this news");
        }
    }

    private void checkCommentOwner(Long commentId, String username) {
        Comment comment = CommentMapper.toEntity(commentService.findById(commentId));
        User currentUser = UserMapper.toEntity(userService.findByUsername(username));

        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not the owner of this comment");
        }
    }

    private Long extractEntityId(HttpServletRequest request, String paramName) {
        Map<String, String> pathVariables = (Map<String, String>)
                request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        if (pathVariables != null && pathVariables.containsKey(paramName)) {
            return Long.parseLong(pathVariables.get(paramName));
        }

        String paramValue = request.getParameter(paramName);
        if (paramValue != null) {
            return Long.parseLong(paramValue);
        }

        throw new IllegalArgumentException("Entity ID not found");
    }

    private HttpServletRequest getCurrentRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    private String getCurrentUsername() {
        HttpServletRequest request = getCurrentRequest();
        String username = request.getHeader("X-User-Id");

        if (username == null || username.trim().isEmpty()) {
            throw new SecurityException("User not authenticated");
        }

        return username;
    }
}
