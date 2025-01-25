package client.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Inject;
import commons.Note;
import commons.NoteCollection;

import java.util.List;


public class NoteCollectionService {

    private final NoteCollectionServerUtils noteCollectionServerUtils;
    private final NoteServerUtils noteServerUtils;

    /**
     * Constructor for the NoteCollectionService.
     *
     * @param noteCollectionServerUtils The NoteCollectionServerUtils to inject.
     * @param noteServerUtils           The NoteServerUtils to inject.
     */
    @Inject
    public NoteCollectionService(NoteCollectionServerUtils noteCollectionServerUtils,
                                 NoteServerUtils noteServerUtils) {
        this.noteCollectionServerUtils = noteCollectionServerUtils;
        this.noteServerUtils = noteServerUtils;
    }

    /**
     * Creates a new collection with a set title.
     *
     * @param title The new title for the collection.
     */
    public void createCollection(String title) throws JsonProcessingException {
        noteCollectionServerUtils.createCollection(new NoteCollection(title, false));
    }

    /**
     * Creates a new default collection with a set title.
     *
     * @param title The new title for the collection.
     */
    public void createCollectionDefault(String title) throws JsonProcessingException {
        noteCollectionServerUtils.createCollection(new NoteCollection(title, true));
    }

    /**
     * Retrieves all the collections that are stored in the database.
     *
     * @return A list containing all note collections from the database.
     */
    public List<NoteCollection> getAllCollections() {
        return noteCollectionServerUtils.getAllCollections();
    }

    /**
     * Deletes a collection with a specified id.
     *
     * @param id The id of the collection that is to be deleted.
     */
    public void deleteCollection(long id) {
        noteCollectionServerUtils.deleteCollection(id);
    }

    /**
     * Adds a note with a specified title to a collection with a specified id.
     *
     * @param note           The note that will be added to the collection.
     * @param noteCollection The collection to which the note will be added.
     */
    public void addNoteToCollection(Note note, NoteCollection noteCollection) {
        noteCollection.addNote(note);
        noteCollectionServerUtils.addNoteToCollection(noteCollection);
    }

    /**
     * Calls the removeNoteFromCollection in NoteCollectionServerUtils with
     * the noteId and collectionId.
     *
     * @param collectionId The id of the collection which will be passed to
     *                     NoteCollectionServerUtils.
     * @param noteId       The id of the note which will be passed to NoteCollectionServerUtils.
     */
    public void removeNoteFromCollection(long collectionId, long noteId) {
        noteCollectionServerUtils.removeNoteFromCollection(collectionId, noteId);
    }

    /**
     * Calls the removeCollectionFromNotes in NoteServerUtils with the noteId and collectionId.
     *
     * @param collectionId The id of the collection which will be passed to
     *                     NoteCollectionServerUtils.
     * @param noteId       The id of the note which will be passed to NoteCollectionServerUtils.
     */
    public void removeCollectionFromNote(long collectionId, long noteId) {
        noteServerUtils.removeCollectionFromNote(collectionId, noteId);
    }

    /**
     * Adds a note with a specified title to a collection with a specified id.
     *
     * @param note           The note to which the collection will be added.
     * @param noteCollection the NoteCollection that will be added to the Note.
     */
    public void addCollectionToNote(Note note, NoteCollection noteCollection) {
        note.addCollection(noteCollection);
        noteServerUtils.updateNoteCollections(note);
    }

    /**
     * Gets the NoteCollection with the specified id.
     *
     * @param id The id of the note that is to be fetched from the database.
     * @return The NoteCollection with the specified id.
     */
    public NoteCollection getNoteCollection(long id) {
        return noteCollectionServerUtils.getNoteCollection(id);
    }

    /**
     * Gets the NoteCollection with the specified partial title.
     *
     * @param title The partial title of the note that is to be fetched from the database.
     * @return The NoteCollection with the specified partial title.
     */
    public List<NoteCollection> getNoteCollectionByTitleContaining(String title) {
        return noteCollectionServerUtils.getCollectionByTitleContaining(title);
    }

    /**
     * Makes the collection with the specified id the default collection.
     *
     * @param id The id of the note that is to be set as default.
     */
    public void makeDefault(long id) {
        noteCollectionServerUtils.makeDefault(id);
    }

    /**
     * Removes the default status from the collection with the specified id.
     *
     * @param id The id of the note that is going to lose its default status.
     */
    public void unDefault(long id) {
        noteCollectionServerUtils.makeNotDefault(id);
    }

    /**
     * Changes the title of the collection with the specified id to the specified title.
     *
     * @param id       The id of the note of which the title is to be changed.
     * @param newTitle The new title that will be assigned to the note.
     */
    public void changeTitle(long id, String newTitle) {
        noteCollectionServerUtils.changeCollectionTitle(id, newTitle);
    }

    /**
     * Retrieves collection with specified title from the database.
     *
     * @param title The title by which the search will be performed.
     * @return The noteCollection that is retrieved from the database.
     */
    public NoteCollection findCollectionByTitle(String title) {
        return noteCollectionServerUtils.findCollectionByTitle(title);
    }

    /**
     * Adds a note to a collection
     *
     * @param note       - the note that needs to be added
     * @param collection - the collection it needs to be added to
     */
    public void noteAddedToCollection(Note note, String collection) {
        if (note != null) {
            NoteCollection theCollection = findCollectionByTitle(collection);

            if (note.getCollections() != null) {
                boolean isCollectionAlreadyAdded = false;

                for (NoteCollection noteCollection : note.getCollections()) {
                    if (noteCollection.getTitle().equals(collection)) {
                        isCollectionAlreadyAdded = true;
                        break;
                    }
                }

                if (!isCollectionAlreadyAdded) {
                    addNoteAndCollection(note, theCollection);
                }
            } else {
                addNoteAndCollection(note, theCollection);
            }
        }
    }

    /**
     * Adds a note to a collection and
     * the collection to the note
     *
     * @param note           - the note that needs to be added
     * @param noteCollection - the collection it needs to be added to
     */
    private void addNoteAndCollection(Note note, NoteCollection noteCollection) {
        addNoteToCollection(note, noteCollection);
        addCollectionToNote(note, noteCollection);
    }
}