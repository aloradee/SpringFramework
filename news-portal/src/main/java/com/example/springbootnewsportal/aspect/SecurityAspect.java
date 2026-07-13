package com.example.springbootnewsportal.aspect;

import com.example.springbootnewsportal.entity.Comment;
import com.example.springbootnewsportal.entity.News;
import com.example.springbootnewsportal.entity.User;
import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.repository.CommentRepository;
import com.example.springbootnewsportal.repository.NewsRepository;
import com.example.springbootnewsportal.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Aspect
@Component
@RequiredArgsConstructor
public class SecurityAspect {

    private final UserRepository userRepository;
    private final NewsRepository newsRepository;
    private final CommentRepository commentRepository;

    @Before("@annotation(ownerCheck)")
    public void checkOwner(JoinPoint joinPoint, OwnerCheck ownerCheck) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ForbiddenException("User not authenticated");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long entityId = extractEntityId(joinPoint, ownerCheck.idParam());

        switch (ownerCheck.entityType()) {
            case "news":
                checkNewsAccess(entityId, currentUser, ownerCheck);
                break;
            case "comment":
                checkCommentAccess(entityId, currentUser, ownerCheck);
                break;
            case "user":
                checkUserAccess(entityId, currentUser, ownerCheck);
                break;
            default:
                throw new IllegalArgumentException("Unknown entity type: " + ownerCheck.entityType());
        }
    }

    private void checkNewsAccess(Long newsId, User currentUser, OwnerCheck ownerCheck) {
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new RuntimeException("News not found"));

        boolean isOwner = news.getAuthor().getId().equals(currentUser.getId());
        boolean hasRequiredRole = hasRequiredRole(currentUser, ownerCheck.allowedRoles());

        if (ownerCheck.onlyOwner() && !isOwner) {
            throw new ForbiddenException("You are not the owner of this news");
        }

        if (!hasRequiredRole && !isOwner) {
            throw new ForbiddenException("You don't have permission to access this news");
        }
    }

    private void checkCommentAccess(Long commentId, User currentUser, OwnerCheck ownerCheck) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        boolean isOwner = comment.getAuthor().getId().equals(currentUser.getId());
        boolean hasRequiredRole = hasRequiredRole(currentUser, ownerCheck.allowedRoles());

        if (ownerCheck.onlyOwner() && !isOwner) {
            throw new ForbiddenException("You are not the owner of this comment");
        }

        if (!hasRequiredRole && !isOwner) {
            throw new ForbiddenException("You don't have permission to access this comment");
        }
    }

    private void checkUserAccess(Long userId, User currentUser, OwnerCheck ownerCheck) {
        boolean isSameUser = currentUser.getId().equals(userId);
        boolean hasRequiredRole = hasRequiredRole(currentUser, ownerCheck.allowedRoles());

        if (ownerCheck.onlyOwner() && !isSameUser) {
            throw new ForbiddenException("You can only access your own profile");
        }

        if (!hasRequiredRole && !isSameUser) {
            throw new ForbiddenException("You don't have permission to access this user");
        }

        if (isUserWithOnlyUserRole(currentUser) && !isSameUser) {
            throw new ForbiddenException("You can only access your own profile");
        }
    }

    private boolean hasRequiredRole(User user, String[] allowedRoles) {
        if (allowedRoles == null || allowedRoles.length == 0) {
            return true;
        }

        List<String> userRoles = user.getRoles().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        return Arrays.stream(allowedRoles)
                .map(String::toLowerCase)
                .anyMatch(userRoles::contains);
    }

    private boolean isUserWithOnlyUserRole(User user) {
        return user.getRoles().size() == 1 &&
                user.getRoles().contains("ROLE_USER");
    }

    private Long extractEntityId(JoinPoint joinPoint, String idParam) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < parameterNames.length; i++) {
            if (parameterNames[i].equals(idParam) && args[i] instanceof Long) {
                return (Long) args[i];
            }
        }

        HttpServletRequest request = ((ServletRequestAttributes)
                RequestContextHolder.currentRequestAttributes()).getRequest();
        Map<String, String> pathVariables = (Map<String, String>)
                request.getAttribute("org.springframework.web.servlet.HandlerMapping.uriTemplateVariables");

        if (pathVariables != null && pathVariables.containsKey(idParam)) {
            return Long.parseLong(pathVariables.get(idParam));
        }

        throw new IllegalArgumentException("Entity ID not found for parameter: " + idParam);
    }
}
