package com.ahmadanka.bookmark_service.controller;

import com.ahmadanka.bookmark_service.dto.CreateBookmarkRequest;
import jakarta.validation.Valid;
import com.ahmadanka.bookmark_service.model.Bookmark;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ahmadanka.bookmark_service.repository.BookmarkRepository;

import java.util.List;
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

    @GetMapping("/bookmarks")
    public List<Bookmark> list(@RequestHeader("X-User-Id") String userId) {
        return repo.findByUserId(userId);
    }

    @GetMapping("/bookmarks/{id}")
    public ResponseEntity<Bookmark> get(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long id) {
        return repo.findByIdAndUserId(id, userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/bookmarks/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long id) {
        Optional<Bookmark> bookmark = repo.findByIdAndUserId(id, userId);
        if(bookmark.isPresent()){
            repo.delete(bookmark.get());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
