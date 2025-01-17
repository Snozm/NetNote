package server.api;

import commons.Note;
import commons.NoteCollection;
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

    private final List<Note> noteHistory = new ArrayList<>();

    private final NoteRepository noteRepository;
    /**
     * constructor of the noteController
     * @param noteRepository - the noteRepository that will be used
     */
    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    /**
     * saves a new note in the database
     * @param note - the note that needs to be saved
     * @return - returns the note that was saved
     */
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

    /**
     * Update a specific note by its title.
     * @param title The note title.
     * @param text The note text content.
     */
    @PutMapping("/updateByTitle")
    public void updateNoteByTitle(@RequestParam String title, @RequestParam String text) {
        var note = noteRepository.findByTitle(title);
        if (note.isPresent()) { //cannot provide an optional to the remove method
            updateNoteService.updateNote(note.get(), title, text);
        } else {
            throw new NoteNotFoundException("Could not find note with title " + title);
        }
    }

    /**
     * Update a specific note by its id.
     * @param title The note title.
     * @param text The note text content.
     * @param id The note id.
     */
    @PutMapping("/update")
    public void updateNote(@RequestParam String title, @RequestParam String text,
                           @RequestParam long id) {
        var note = noteRepository.findById(id);
        if (note.isPresent()) { //cannot provide an optional to the remove method
            updateNoteService.updateNoteContent(id, text);
            updateNoteService.updateNoteTitle(id, title);
        } else {
            throw new NoteNotFoundException("Could not find note with id " + id);
        }
    }

    /**
     * Updates the NoteCollection list of a Note (only used after addition, so subject to refactor).
     * @param note The Note of which the NoteCollection list should be updated.
     * @return 200 OK if the update is succesful.
     */
    @PutMapping("/updateCollections")
    public ResponseEntity<Note> updateNoteCollections(@RequestParam Note note) {
        Note newNote = updateNoteService.updateCollections(note);
        return ResponseEntity.ok(newNote);
    }

    /**
     * Removes a NoteCollection from the collection list of a Note.
     * @param noteId The id of the Note.
     * @param collectionId The id of the NoteCollection.
     * @return 200 OK if successful.
     */
    @PutMapping("/removeCollectionFromNote/{noteId}/{collectionId}")
    public ResponseEntity<String> removeCollectionFromNote(@PathVariable long noteId,
                                                           @PathVariable long collectionId) {
        var note = noteRepository.findById(noteId);
        if (note.isPresent()) {
            note.get().getCollections().remove(0);
            noteRepository.save(note.get());
            return ResponseEntity.ok("Note " + note.get().getTitle() +
                    " removed from collection " + collectionId);
        }
        throw new NoteNotFoundException("Could not find note with id " + noteId);
    }


    /**
     * updates the text of a note in the database
     * @param id - the id of the note that needs to be updated
     * @param text - the new text of the note
     * @return - returns the note that was updated as a ResponseEntity
     */
    @PatchMapping("/updateNote")
    public ResponseEntity<Note> updateNoteContent(Long id, @RequestBody String text){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.updateNoteContent(id, text);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    /**
     * updates the title of a note in the database
     * @param id - the id of the note that needs to be updated
     * @param title - the new title of the note
     * @return - returns the note that was updated as a ResponseEntity
     */
    @PatchMapping("/updateTitle")
    public ResponseEntity<Note> updateNoteTitle(Long id, @RequestBody String title){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.updateNoteTitle(id, title);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    /**
     * Adds a new tag to the content of the note
     * @param id - id of the note
     * @param tagId - id of the tag
     * @return - Returns the note as a ResponseEntity
     */
    @PatchMapping("/addTag")
    public ResponseEntity<Note> addTag(Long id, @RequestBody Long tagId){
        if(id == null ){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.addTag(id, tagId);
        noteHistory.add(newNote);
        return ResponseEntity.ok(newNote);
    }

    /**
     * reverts the last update of the note
     * @param id - the id of the note that needs to be reverted
     * @return - returns the note that was reverted as a ResponseEntity
     */
    @PutMapping
    public ResponseEntity<Note> undoLastUpdate(Long id){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        Note newNote = updateNoteService.resetNote(id, noteHistory);
        return ResponseEntity.ok(newNote);
    }
    /**
     * gets all the notes stored in the database
     * @return - returns all the notes stored in the database
     */
    @GetMapping
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    /**
     * gets a note with the id stored in the database
     * @param id - the id of the note that is being requested
     * @return - returns the note with the id
     */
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

    /**
     * Get all notes that belong to the given collection.
     * @param collection The note collection.
     * @return List of notes.
     */
    @GetMapping("/getByCollection/{collection}")
    public List<Note> getNoteByCollection(@PathVariable String collection) {
        var allNotes = noteRepository.findAll();
        var noteList = new ArrayList<Note>();

        if (allNotes == null) {
            return noteList;
        }
        for (Note note : allNotes) {
            if (note.getCollections() != null) {
                for (NoteCollection noteCollection : note.getCollections()) {
                    if (noteCollection.getTitle().equals(collection)) {
                        noteList.add(note);
                        break;
                    }
                }
            }
        }
        return noteList;
    }

    /**
     * gets the latest (or biggest) id that is saved in the database
     * @return - returns the id
     */
    @GetMapping("latestId/")
    public long getLatestId() {
        if(noteRepository.getMaxId().isPresent()){
            return noteRepository.getMaxId().get();
        }
        return -1;
    }

    /**
     * Gets all notes from the database that have a given partial title
     * @param title the partial title that the notes should be fetched by
     * @return a List of all found notes with the given partial title
     */
    @GetMapping("/getByTitleContaining/{title}")
    public List<Note> getNoteByTitleContaining(@PathVariable String title) {
        return noteRepository.findByTitleContaining(title);
    }

    /**
     * Gets all notes from the database that have a given partial text
     * @param text the partial text that the notes should be fetched by
     * @return a List of all found notes with the given partial text
     */
    @GetMapping("/getByTextContaining/{text}")
    public List<Note> getNoteByTextContaining(@PathVariable String text) {
        return noteRepository.findByTextContaining(text);
    }
}
