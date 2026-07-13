package com.example.springbootnewsportal.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OwnerCheck {
    String entityType();
    String idParam() default "id";
    String[] allowedRoles() default {};
    boolean onlyOwner() default false;
}
