package com.example.controller;

import com.example.dto.NoteRequest;
import com.example.entity.Note;
import com.example.entity.User;
import com.example.service.NoteService;
import com.example.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/notes")
public class NotesController {

    private final NoteService noteService;
    private final UserService userService;

    public NotesController(NoteService noteService, UserService userService) {
        this.noteService = noteService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> createNote(@Valid @RequestBody NoteRequest request, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
            }

            Note note = noteService.createNote(request.getTitle(), request.getContent(), user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", note.getId());
            response.put("title", note.getTitle());
            response.put("content", note.getContent());
            response.put("createdAt", note.getCreatedAt());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserNotes(Authentication authentication) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
        }

        List<Note> notes = noteService.getNotesByUser(user);
        return ResponseEntity.ok(notes.stream().map(this::mapNoteToResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getNote(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
        }

        Optional<Note> noteOpt = noteService.getNoteByIdAndUser(id, user);
        if (noteOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Note not found"));
        }

        return ResponseEntity.ok(mapNoteToResponse(noteOpt.get()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @Valid @RequestBody NoteRequest request, 
                                        Authentication authentication) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
        }

        try {
            Optional<Note> updatedNote = noteService.updateNote(id, request.getTitle(), request.getContent(), user);
            if (updatedNote.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Note not found"));
            }

            return ResponseEntity.ok(mapNoteToResponse(updatedNote.get()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
        }

        boolean deleted = noteService.deleteNote(id, user);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Note not found"));
        }

        return ResponseEntity.ok(Map.of("message", "Note deleted successfully"));
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    private Map<String, Object> mapNoteToResponse(Note note) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", note.getId());
        response.put("title", note.getTitle());
        response.put("content", note.getContent());
        response.put("createdAt", note.getCreatedAt());
        response.put("updatedAt", note.getUpdatedAt());
        return response;
    }
}