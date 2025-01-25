package client.utils;

import com.google.inject.Inject;
import commons.Note;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NoteService {

    private final NoteServerUtils noteServerUtils;

    private final List<String> noteTitles = new ArrayList<>();

    /**
     * Constructor for the NoteService.
     * @param noteServerUtils The NoteServerUtils to inject.
     */
    @Inject
    public NoteService(NoteServerUtils noteServerUtils) {
        this.noteServerUtils = noteServerUtils;
    }

    /**
     * Gets a list of all notes from the database.
     * @return - all the notes from the database
     */
    public List<String> getNotesFromServer() {
        noteTitles.clear();
        for(Note note : noteServerUtils.getNotes()){
            noteTitles.add(note.getTitle());
        }
        return noteTitles;
    }

    /**
     * Gets the note from  the database by searching for the title
     * @param title - the title to search for
     * @return - the note that was searched for
     */
    public Note getNoteByTitle(String title) {
        return noteServerUtils.getNoteByTitle(title);
    }

    /**
     * Deletes the note from the database by searching for the title
     * @param title - the title of the note to delete
     */
    public void deleteNote(String title) {
        noteServerUtils.deleteNote(title);
    }

    /**
     * adds a note to the database and returns the id of the new note
     * @param note - the note that needs to be added to the database
     * @return - returns the id of the new note and returns -1 if
     * the note is already in the database
     */
    public long addNote(Note note) {
        note.setId(noteServerUtils.getLatestId()+1);
        for(Note n : noteServerUtils.getNotes()){
            if(n.getTitle().equals(note.getTitle())){
                return -1;
            }
        }
        noteServerUtils.addNote(note);
        return note.getId();
    }

    /**
     * updates a note that is saved in the database that has a certain id
     * @param title - the new title of the note
     * @param text - the new text that the note contains
     * @param id - the id of the note that needs to be updated
     */
    public void updateNote(String title, String text, long id) {
        noteServerUtils.updateNote(title, text, id);
    }

    /**
     * gets a list of notes that contain the passed in text in the title
     * @param text - the text that needs to be in the title
     * @return - return the list of the notes that have the passed in text in the title
     */
    public List<Note> getNoteByTitleContaining(String text){
        return noteServerUtils.getNoteByTitleContaining(text);
    }

    /**
     * gets a list of notes that contain the passed in text in the content of the note
     * @param text - the text that needs to be in the content
     * @return - return the list of the notes that have the passed in text in the content
     */
    public List<Note> getNoteByTextContaining(String text){
        return noteServerUtils.getNoteByTextContaining(text);
    }

    /**
     * gets the notes that are saved in a certain collection
     * @param collection - the collection the requested notes are saved in
     * @return - a list of notes that is saved on the database in that collection
     */
    public List<Note> getNotesByCollection(String collection){
        return noteServerUtils.getNotesByCollection(collection);
    }

    /**
     * Removes collection with specified id from the collection list of the Note with noteId.
     * @param noteId The id of the note from which the collection should be removed.
     * @param collectionId The id of the collection that should be removed from the collection list.
     */
    public void removeCollectionFromNote(long noteId, long collectionId) {
        noteServerUtils.removeCollectionFromNote(noteId, collectionId);
    }

    /**
     * converts a list of notes to a list of the titles of those notes
     * @param noteList - the list of notes to convert
     * @return - the list of titles of that list
     */
    public List<String> getTitlesOfNoteList(List<Note> noteList){
        List<String> titles = new ArrayList<>();
        for(Note note : noteList){
            titles.add(note.getTitle());
        }
        return titles;
    }
    /**
     * Searches on the server if there notes that correspond with
     * the entered text
     * @param text - the text that was entered in the searchbar
     * @return - returns the list of titles of notes that were found
     */
    public List<String> searchForNotes(String text){
        Set<Note> notes = new HashSet<>();
        notes.addAll(getNoteByTitleContaining(text));
        notes.addAll(getNoteByTextContaining(text));

        List<String> result = new ArrayList<>();

        for (Note note : notes) {
            result.add(note.getTitle());
        }
        return result;
    }
}
