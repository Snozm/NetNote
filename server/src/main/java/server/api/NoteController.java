package server.api;

import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.UpdateNoteService;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@RestController
@RequestMapping("api/notes")
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @PostMapping
    public Note createNote(Note note) {
        noteHistory.add(note);
        return noteRepository.save(note);
    }

    @Autowired
    private UpdateNoteService updateNoteService;

    private List<Note> noteHistory = new ArrayList<>();

    @PatchMapping
    public ResponseEntity<Note> updateNoteContent(Long id, @RequestBody String text){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.updateNoteContent(id, text);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    @PatchMapping
    public ResponseEntity<Note> updateNoteTitle(Long id, @RequestBody String title){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.updateNoteTitle(id, title);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    @PutMapping
    public ResponseEntity<Note> undoLastUpdate(Long id){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.resetNote(id, noteHistory);
        return ResponseEntity.ok(newNote);
    }

    @GetMapping
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Note> getNote(@PathVariable long id) {
        return noteRepository.findById(id);
    }
}
