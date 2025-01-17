package server;

import commons.Note;
import commons.NoteCollection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import server.database.NoteCollectionRepository;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;

@Service
public class NoteCollectionService {
    private final NoteCollectionRepository noteCollectionRepository;
    private final NoteRepository noteRepository;

    /**
     * Constructor for the Note Collection Service.
     * @param noteCollectionRepository The Note Collections from the database.
     * @param noteRepository The Notes from the database.
     */
    @Autowired
    public NoteCollectionService(NoteCollectionRepository noteCollectionRepository,
                                 NoteRepository noteRepository) {
        this.noteCollectionRepository = noteCollectionRepository;
        this.noteRepository = noteRepository;
    }

    /**
     * Logic for creating a new Note Collection in the database.
     * A new Note Collection is set as non-default during creation.
     * @param collection Title for the new Note Collection.
     * @return Database with the new added Note Collection.
     */
    public NoteCollection createNoteCollection(NoteCollection collection) {
        return noteCollectionRepository.save(collection);
    }

    /**
     * Logic for getting all Note Collections from the database.
     * @return All Note Collections from the database.
     */
    public List<NoteCollection> getAllNoteCollections() {
        return noteCollectionRepository.findAll();
    }

    /**
     * Logic for getting a Note Collection by its ID.
     * @param id The Note Collection ID.
     * @return An optional Note with that ID.
     */
    public Optional<NoteCollection> getNoteCollection(long id) {
        return noteCollectionRepository.findById(id);
    }

    /**
     * Logic for deleting a Note Collection from the database by its ID.
     * @param id The Note Collection ID.
     */
    public void deleteNoteCollection(long id) {
        noteCollectionRepository.deleteById(id);
    }

    /**
     * Make a Note Collection the default collection and 'un-default' the previous one.
     * @param id The Note Collection to make the default.
     */
    @Transactional
    public void makeNoteCollectionDefault(long id) {
        noteCollectionRepository.findByIsDefaultTrue().ifPresent(existingDefault -> {
            existingDefault.setNotDefault();
            noteCollectionRepository.save(existingDefault);
        });

        noteCollectionRepository.findById(id).ifPresent(newDefault -> {
            newDefault.setDefault();
            noteCollectionRepository.save(newDefault);
        });
    }

    /**
     * 'Un-default' a Note Collection if it exists, and it's the current default.
     * @param id The Note Collection to 'un-default'.
     */
    public void makeNoteCollectionNotDefault(long id) {
        NoteCollection noteCollection = noteCollectionRepository.findById(id).orElse(null);
        if(noteCollection != null && noteCollection.isDefault()) {
            noteCollection.setNotDefault();
        }
    }

    /**
     * Change the title of an existing Note Collection.
     * @param id The ID of the Note Collection.
     * @param newTitle The new title for the collection.
     */
    @Transactional
    public void changeCollectionTitle(long id, String newTitle) {
        noteCollectionRepository.findById(id)
                .ifPresent(noteCollection -> {
                    noteCollection.setTitle(newTitle);
                    noteCollectionRepository.save(noteCollection);
                });
    }

    /**
     * Saves a note that has had a new note added.
     * @param noteCollection The updated noteCollection (with new Notes added)
     *                      that has to be saved in DB.
     */
    public void addNoteToCollection(NoteCollection noteCollection) {
        noteCollectionRepository.save(noteCollection);
    }

    /**
     * Removes a Note from a Collection.
     * @param collectionId The id of the NoteCollection.
     * @param noteId The id of the Note.
     * @return 200 OK if successful, null else (ran into some issues with this).
     */
    public ResponseEntity<String> removeNoteFromCollection(long collectionId, long noteId) {
        var noteCollection = noteCollectionRepository.findById(collectionId);
        if (noteCollection.isPresent()) {
            for (Note note : noteCollection.get().getNotes()) {
                if (note.getId() == noteId) {
                    noteCollection.get().getNotes().remove(note);
                    noteCollectionRepository.save(noteCollection.get());
                    return ResponseEntity.ok("Successfully removed note from collection!");
                }
                return null;// ResponseEntity.status(HttpStatus.NOT_FOUND).body
                // ("Did not find matching NOTE");
            }
        } return null;// ResponseEntity.status(HttpStatus.NOT_FOUND).body
        // ("Did not find the NOTECOLLECTION");
    }

    /**
     * Retrieves collection with the same title as the title that is passed in.
     * @param title The title of the collection we want to find.
     * @return An optional NoteCollection which is empty when the collection is not found.
     */
    public Optional<NoteCollection> getCollectionByTitle(String title) {
        return noteCollectionRepository.findByTitle(title);
    }

}
