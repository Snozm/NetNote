package server.api;

import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;

@RestController
@RequestMapping("api/notes")
public class NoteController {

    private final NoteRepository noteRepository;

    public NoteController(NoteRepository repo) {
        this.noteRepository = repo;
    }

    @PostMapping(path = "/")
    public ResponseEntity<Note> createNote(@RequestBody Note note) {
        if(nullOrEmpty(note.getText()) || nullOrEmpty(note.getTitle())){
            return ResponseEntity.badRequest().build();
        }

        Note saved = noteRepository.save(note);
        return ResponseEntity.ok(saved);
    }

    public static boolean nullOrEmpty(String s){
        return s == null || s.isEmpty();
    }

    @GetMapping(path ="/all")
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNote(@PathVariable long id) {
        if (id < 0 || !noteRepository.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(noteRepository.findById(id).get());
    }
}
