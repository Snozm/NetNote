package server.api;

import commons.NoteCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.service.NoteCollectionService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/note-collections")
public class NoteCollectionController {

    private final NoteCollectionService noteCollectionService;

    /**
     * Constructor for the Note Collection Controller, injecting the Note Collection Service.
     * @param noteCollectionService The Note Collection Service where all the business logic is.
     */
    @Autowired
    public NoteCollectionController(NoteCollectionService noteCollectionService) {
        this.noteCollectionService = noteCollectionService;
    }

    /**
     * saves a new notecollection in the database
     * @param title - the notecollection that needs to be saved
     * @return - returns the notecollection that was saved
     */
    @PostMapping
    public ResponseEntity<NoteCollection> createNoteCollection(@RequestBody String title) {
        NoteCollection created = noteCollectionService.createNoteCollection(title);
        return ResponseEntity.ok(created);
    }

    /**
     * gets all the notecollections saved in the database
     * @return - returns all the notecollections
     */
    @GetMapping
    public ResponseEntity<List<NoteCollection>> getAllNoteCollections() {
        List<NoteCollection> collections = noteCollectionService.getAllNoteCollections();
        return ResponseEntity.ok(collections);
    }

    /**
     * get a notecollection with a certain id
     * @param id - the id of the notecollection that is being requested
     * @return - returns the notecollection with the id, or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Optional<NoteCollection>> getNoteCollection(@PathVariable long id) {
        Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
        if (collection.isPresent()) {
            return ResponseEntity.ok(collection);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Deletes a Note Collection by ID.
     * @param id The Note Collection to delete.
     * @return 204 no content if successful, or 404 if not found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoteCollection(@PathVariable long id) {
        Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
        if (collection.isPresent()) {
            noteCollectionService.deleteNoteCollection(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Make a Note Collection the default collection.
     * @param id The Note Collection to make default.
     * @return 200 if successful, or 404 if not found.
     */
    @PutMapping("/{id}/default")
    public ResponseEntity<Void> makeDefault(@PathVariable long id) {
        Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
        if (collection.isPresent()) {
            noteCollectionService.makeNoteCollectionDefault(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Unmark a Note Collection as the default collection.
     * @param id The Note Collection to make not default.
     * @return 200 ok if successful, or 404 if not found
     */
    @PutMapping("/{id}/not-default")
    public ResponseEntity<Void> makeNotDefault(@PathVariable long id) {
        Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
        if (collection.isPresent() && collection.get().isDefault()) {
            noteCollectionService.makeNoteCollectionNotDefault(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
