package com.example.springbootnewsportal.repository;

import com.example.springbootnewsportal.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NewsRepository extends JpaRepository<News, Long>, JpaSpecificationExecutor<News> {

    @Query("SELECT n FROM News n LEFT JOIN FETCH n.author LEFT JOIN FETCH n.category WHERE n.id = :id")
    Optional<News> findByIdWithRelations(@Param("id") Long id);

    @Query("SELECT n FROM News n LEFT JOIN FETCH n.author LEFT JOIN FETCH n.category LEFT JOIN FETCH n.comments WHERE n.id = :id")
    Optional<News> findByIdWithComments(@Param("id") Long id);
}
