package server.api;

import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.UpdateNoteService;
import server.api.Exceptions.NoteNotFoundException;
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
        return noteRepository.save(note);
    }

    /**
     * Deletes notes from the server
     * @param title : title by which the note is removed
     */
    @DeleteMapping("/delete")
    public void deleteNote(@RequestParam String title) {
        var note = noteRepository.findByTitle(title);
        if (note.isPresent()) { //cannot provide an optional to the remove method
            noteHistory.remove(note.get());
            noteRepository.delete(note.get());
        } else {
            throw new NoteNotFoundException("Could not find note with title " + title);
        }
    }

    @PutMapping("/update")
    public void updateNoteByTitle(@RequestParam String title, @RequestParam String text) {
        var note = noteRepository.findByTitle(title);
        if (note.isPresent()) { //cannot provide an optional to the remove method
            updateNoteService.updateNote(note.get(), title, text);
        } else {
            throw new NoteNotFoundException("Could not find note with title " + title);
        }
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

    /**
     * gets the note that is saved in the database with a certain title
     * @param title - the title that needs to be searched for
     * @return - returns the note that was found
     */
    @GetMapping("/getByTitle/{title}")
    public Note getNoteByTitle(@PathVariable String title) {
        if(noteRepository.findByTitle(title).isPresent()) {
            return noteRepository.findByTitle(title).get();
        }
        return null;
    }
}
