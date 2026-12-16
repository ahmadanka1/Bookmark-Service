package com.ahmadanka.bookmark_service.repository;

import com.ahmadanka.bookmark_service.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUserId(String userId);
    Optional<Bookmark> findByUserIdAndUrl(String userId, String url);
    Optional<Bookmark> findByIdAndUserId(Long id, String userId);
}
