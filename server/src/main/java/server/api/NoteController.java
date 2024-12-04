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
    private UpdateNoteService updateNoteService;

    private List<Note> noteHistory = new ArrayList<>();

    private NoteRepository noteRepository;
    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @PostMapping("/add")
    public Note createNote(@RequestBody Note note) {
        noteHistory.add(note);
        System.out.println(noteRepository.save(note));
        return noteRepository.save(note);
    }

    @PatchMapping("/updateNote")
    public ResponseEntity<Note> updateNoteContent(Long id, @RequestBody String text){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.updateNoteContent(id, text);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    @PatchMapping("/updateTitle")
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
