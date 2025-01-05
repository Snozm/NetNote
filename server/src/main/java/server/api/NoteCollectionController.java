package server.api;

import commons.NoteCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;
import server.service.NoteCollectionService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/note-collections")
public class NoteCollectionController {

    private final NoteCollectionService noteCollectionService;
    private final NoteRepository noteRepository;

    /**
     * Constructor for the Note Collection Controller, injecting the Note Collection Service.
     * @param noteCollectionService The Note Collection Service where all the business logic is.
     * @param noteRepository The Notes from the database.
     */
    @Autowired
    public NoteCollectionController(NoteCollectionService noteCollectionService,
                                    NoteRepository noteRepository) {
        this.noteCollectionService = noteCollectionService;
        this.noteRepository = noteRepository;
    }

    /**
     * saves a new notecollection in the databased
     * @param title - the notecollection that needs to be saved
     * @return - returns the notecollection that was saved
     */
    @PostMapping("/createNoteCollection")
    public ResponseEntity<String> createNoteCollection(@RequestBody String title) {
        // Check if collection with title already exists.
        List<NoteCollection> allCollections = noteCollectionService.getAllNoteCollections();
        boolean exists = allCollections
                .stream()
                .anyMatch(c -> c.getTitle().equals(title));
        if (exists) {
            return ResponseEntity.status(409).body("A collection with this title already exists.");
        }
        // Try to create collection, else show server error.
        try {
            NoteCollection created = noteCollectionService.createNoteCollection(title);
            return ResponseEntity.ok("Collection created successfully: " + created.getTitle());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: Unable to create collection. "
                    + e.getMessage());
        }
    }

    /**
     * gets all the notecollections saved in the database
     * @return - returns all the notecollections
     */
    @GetMapping("/getAllCollections")
    public ResponseEntity<List<NoteCollection>> getAllNoteCollections() {
        try {
            List<NoteCollection> collections = noteCollectionService.getAllNoteCollections();
            return ResponseEntity.ok(collections);
        } catch (Exception e) {
            return null; //temporary, to be fixed later.
        }
    }

    /**
     * get a notecollection with a certain id
     * @param id - the id of the notecollection that is being requested
     * @return - returns the notecollection with the id, or 404 if not found.
     */
    @GetMapping("/getCollection/{id}")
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
    @DeleteMapping("/deleteCollection/{id}")
    public ResponseEntity<String> deleteNoteCollection(@PathVariable long id) {
        try {
            Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
            if (collection.isPresent()) {
                noteCollectionService.deleteNoteCollection(id);
                return ResponseEntity.status(200).body("Collection: "
                        + collection.get().getTitle() + " deleted successfully.");
            } else {
                return ResponseEntity.status(404).body("Collection with id: " + id + " not found.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: Unable to delete collection. "
                    + e.getMessage());
        }
    }

    /**
     * Make a Note Collection the default collection.
     * @param id The Note Collection to make default.
     * @return 200 if successful, or 404 if not found.
     */
    @PutMapping("/makeDefault/{id}")
    public ResponseEntity<String> makeDefault(@PathVariable long id) {
        try {
            Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
            if (collection.isPresent()) {
                noteCollectionService.makeNoteCollectionDefault(id);
                return ResponseEntity.ok("Collection: " + collection.get().getTitle() +
                        " is now default.");
            } else {
                return ResponseEntity.status(404).body("Collection with id: " + id + " not found.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: " +
                    "Unable to make collection default. " + e.getMessage());
        }
    }

    /**
     * Unmark a Note Collection as the default collection.
     * @param id The Note Collection to make not default.
     * @return 200 ok if successful, or 404 if not found
     */
    @PutMapping("/unDefault/{id}")
    public ResponseEntity<String> makeNotDefault(@PathVariable long id) {
        try {
            Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
            if (collection.isPresent() && collection.get().isDefault()) {
                noteCollectionService.makeNoteCollectionNotDefault(id);
                return ResponseEntity.ok("Collection: " + collection.get().getTitle() +
                        " is no longer default.");
            } else {
                return ResponseEntity.status(404).body("There is no default collection with id: "
                        + id + ".");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: " +
                    "Unable to make collection not default. " + e.getMessage());
        }
    }

    /**
     * Change the title of a Note Collection.
     * @param id The ID of the collection.
     * @param newTitle The new title for the collection.
     * @return 200 OK if successful, else 404 NOT FOUND.
     */
    @PutMapping("/changeTitle/{id}")
    public ResponseEntity<String> changeCollectionTitle(@PathVariable long id,
                                                        @RequestBody String newTitle) {
        try {
            Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
            if (collection.isPresent()) {
                noteCollectionService.changeCollectionTitle(id, newTitle);
                return ResponseEntity.ok("Collection title changed successfully to: " + newTitle);
            } else {
                return ResponseEntity.status(404).body("Collection not found with id: " + id);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: " +
                    "Unable to change collection title. " + e.getMessage());
        }
    }

    /**
     * Adds a Note by title to a Collection by id.
     * @param data The data pair of the note title and the collection id.
     * @return HTTP 200 when succesful. HTTP 404 when either note or collection are not found,
     *                                  or HTTP 500 in case of an internal server error.
     */
    @PutMapping("/addNoteToCollection")
    public ResponseEntity<String> addNoteToCollection(@RequestBody ArrayList<String> data) {
        var id = Long.parseLong(data.get(0));
        var title = data.get(1);

        try {
            Optional<NoteCollection> collection = noteCollectionService.getNoteCollection(id);
            if (collection.isPresent()) {
                var note = noteRepository.findByTitle(title);
                if (note.isPresent()) {
                    noteCollectionService.addNoteToCollection(id, title);
                    //noteCollectionService.addCollectionToNote(id, title);
                    return ResponseEntity.ok("Note added successfully to collection: "
                            + collection.get().getTitle());
                } else {
                    return ResponseEntity.status(404).body("Note with title " + title
                            + " not found.");
                }
            } else {
                return ResponseEntity.status(404).body("NoteCollection with id " + id
                        + " not found.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error: " + e.getMessage());
        }
    }
}
