package com.example.springbootnewsportal.repository;

import com.example.springbootnewsportal.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByTitleAndAuthor(String title, String author);

    @Query("SELECT b FROM Book b WHERE LOWER(b.category.name) = LOWER(:categoryName)")
    List<Book> findByCategoryName(@Param("categoryName") String categoryName);

    boolean existsByTitleAndAuthor(String title, String author);
}
