package server.api;

import commons.NoteCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.NoteCollectionService;
import server.database.NoteCollectionRepository;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/note-collections")
public class NoteCollectionController {

    private final NoteCollectionService noteCollectionService;
    private final NoteRepository noteRepository;
    private final NoteCollectionRepository noteCollectionRepository;

    /**
     * Constructor for the Note Collection Controller, injecting the Note Collection Service.
     * @param noteCollectionService The Note Collection Service where all the business logic is.
     * @param noteRepository The Notes from the database.
     * @param noteCollectionRepository The NoteCollections from the database.
     */
    @Autowired
    public NoteCollectionController(NoteCollectionService noteCollectionService,
                                    NoteRepository noteRepository,
                                    NoteCollectionRepository noteCollectionRepository) {
        this.noteCollectionService = noteCollectionService;
        this.noteRepository = noteRepository;
        this.noteCollectionRepository = noteCollectionRepository;
    }

    /**
     * saves a new notecollection in the databased
     * @param collection - the notecollection that needs to be saved
     * @return - returns the notecollection that was saved
     */
    @PostMapping("/createNoteCollection")
    public ResponseEntity<NoteCollection> createNoteCollection(
            @RequestBody NoteCollection collection) {
        return ResponseEntity.ok(noteCollectionService.createNoteCollection(collection));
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
                                                        @RequestParam String newTitle) {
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
     * Retrieves an optional noteCollection from the database by title search,
     * returns it if it is present.
     * @param title The title used to perform title search.
     * @return 200 OK and the retrieved collection or
     * 404 if the collection with a certain title could not be found.
     */
    @GetMapping("/getCollectionByTitle/{title}")
    public ResponseEntity<NoteCollection> getCollectionByTitle(@PathVariable String title) {
        var retrievedCollection = noteCollectionService.getCollectionByTitle(title);
        if (retrievedCollection.isPresent()) {
            return ResponseEntity.ok(retrievedCollection.get());
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Add a note to a collection. The noteCollection with updated values
     * for Notes is passed in and gets saved.
     * @param noteCollection the updated noteCollection that has to be added to the database.
     * @return HTTP 200 when successful.
     */
    @PutMapping("/addNoteToCollection")
    public ResponseEntity<String> addNoteToCollection(@RequestBody NoteCollection noteCollection) {
        noteCollectionService.addNoteToCollection(noteCollection);
        return ResponseEntity.ok("Collection updated successfully.");
    }

    /**
     * Removes a Note from a NoteCollection's note list.
     * @param collectionId The id of the NoteCollection.
     * @param noteId The id of the Note.
     * @return The ResponseEntity that is returned by the NoteCollectionService.
     */
    @PutMapping("/removeNoteFromCollection/{collectionId}/{noteId}")
    public ResponseEntity<String> removeNoteFromCollection(@PathVariable long collectionId,
                                                           @PathVariable long noteId) {
        return noteCollectionService.removeNoteFromCollection(collectionId, noteId);
    }

    /**
     * Gets all collections from the database that have a given partial title
     * @param title the partial title that the collections should be fetched by
     * @return a List of all found collections with the given partial title
     */
    @GetMapping("/getByTitleContaining/{title}")
    public List<NoteCollection> getNoteByTitleContaining(@PathVariable String title) {
        return noteCollectionRepository.findByTitleContaining(title);
    }
}
