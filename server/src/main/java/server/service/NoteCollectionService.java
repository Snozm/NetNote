package server.service;

import commons.Note;
import commons.NoteCollection;
import org.springframework.beans.factory.annotation.Autowired;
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
    public NoteCollectionService(NoteCollectionRepository noteCollectionRepository, NoteRepository noteRepository) {
        this.noteCollectionRepository = noteCollectionRepository;
        this.noteRepository = noteRepository;
    }

    /**
     * Logic for creating a new Note Collection in the database.
     * A new Note Collection is set as non-default during creation.
     * @param title Title for the new Note Collection.
     * @return Database with the new added Note Collection.
     */
    public NoteCollection createNoteCollection(String title) {
        NoteCollection noteCollection = new NoteCollection(title, false);
        return noteCollectionRepository.save(noteCollection);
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
    public void changeCollectionTitle(long id, String newTitle) {
        noteCollectionRepository.findById(id)
                .ifPresent(noteCollection -> noteCollection.setTitle(newTitle));
    }

    /**
     * Add a note to a collection.
     * @param id The ID of the Note Collection.
     * @param title The title of the note that is to be added to the collection.
     */
    public void addNoteToCollection(long id, String title) {
        var note = noteRepository.findByTitle(title);
        if(note.isPresent()) {
            noteCollectionRepository.findById(id)
                    .ifPresent(noteCollection -> noteCollection.addNote(note.get()));
        }
    }

    public void addCollectionToNote(long id, String title) {
        var collection = noteCollectionRepository.findById(id);
        if(collection.isPresent()) {
            var note = noteRepository.findByTitle(title);
            if(note.isPresent()) {
                note.get().addCollection(collection.get());
            }
        }
    }
}
