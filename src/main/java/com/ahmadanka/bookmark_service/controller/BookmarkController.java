package com.ahmadanka.bookmark_service.controller;

import com.ahmadanka.bookmark_service.dto.CreateBookmarkRequest;
import jakarta.validation.Valid;
import com.ahmadanka.bookmark_service.model.Bookmark;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import com.ahmadanka.bookmark_service.repository.BookmarkRepository;

import java.util.Optional;

@RestController
public class BookmarkController {

    private final BookmarkRepository repo;

    public BookmarkController(BookmarkRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/bookmarks")
    public ResponseEntity<Bookmark> create(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateBookmarkRequest req) {
        String url = req.url().trim();

        Optional<Bookmark> existing = repo.findByUserIdAndUrl(userId, url);
        if (existing.isPresent()) {
            return ResponseEntity.ok(existing.get());
        }

        try {
            Bookmark saved = repo.save(new Bookmark(userId, url));
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }
        catch (DataIntegrityViolationException e){
            Bookmark winner = repo.findByUserIdAndUrl(userId, url).orElseThrow();
            return ResponseEntity.ok(winner);
        }
    }
}
