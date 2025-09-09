package com.example.service;

import com.example.entity.Note;
import com.example.entity.User;
import com.example.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Note createNote(String title, String content, User owner) {
        Note note = new Note(title, content, owner);
        return noteRepository.save(note);
    }

    public List<Note> getNotesByUser(User owner) {
        return noteRepository.findByOwner(owner);
    }

    public Optional<Note> getNoteByIdAndUser(Long id, User owner) {
        return noteRepository.findByIdAndOwner(id, owner);
    }

    public Optional<Note> updateNote(Long id, String title, String content, User owner) {
        Optional<Note> noteOpt = noteRepository.findByIdAndOwner(id, owner);
        if (noteOpt.isPresent()) {
            Note note = noteOpt.get();
            note.setTitle(title);
            note.setContent(content);
            note.preUpdate();
            return Optional.of(noteRepository.save(note));
        }
        return Optional.empty();
    }

    public boolean deleteNote(Long id, User owner) {
        Optional<Note> noteOpt = noteRepository.findByIdAndOwner(id, owner);
        if (noteOpt.isPresent()) {
            noteRepository.delete(noteOpt.get());
            return true;
        }
        return false;
    }
}