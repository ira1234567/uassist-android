package com.assist.server.repo;

import com.assist.server.model.News;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findAllByCityIdOrderByPublishedAtDesc(Long cityId);

    List<News> findAllByCityIdAndPublishedAtBetween(Long cityId, LocalDateTime start, LocalDateTime end);
}
