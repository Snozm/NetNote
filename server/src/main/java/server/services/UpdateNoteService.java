package server.services;

import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.NoteRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UpdateNoteService {

    private final NoteRepository noteRepository;

    /**
     * Constructor of the update note service
     * @param noteRepository - the note repository that will be used
     */
    @Autowired
    public UpdateNoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }


    /**
     * Update the title and content of a certain note and save it in the database.
     * @param note The note to update.
     * @param title The note title.
     * @param text The note text content.
     */
    public void updateNote(Note note, String title, String text) {
        note.setText(text);
        note.setTitle(title);
        noteRepository.save(note);
    }

    /**
     * updates the note text and saves it in the database
     * @param id - the id of the note that needs to be updated
     * @param text - the new text
     * @return - returns the updated that is saved in the database
     */
    public Note updateNoteContent(long id, String text){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note.setText(text);
        return noteRepository.save(note);
    }

    /**
     * updates the note title and saves it in the database
     * @param id - the id of the note that needs to be updated
     * @param title - the new title
     * @return - returns the updated that is saved in the database
     */
    public Note updateNoteTitle(long id, String title){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note.setTitle(title);
        return noteRepository.save(note);
    }

    /**
     * resets the note  and saves it in the database
     * @param id - the id of the note that needs to be reverted
     * @param noteHistory - the history of the note
     * @return - returns the reverted that is saved in the database
     */
    public Note resetNote(Long id, List<Note> noteHistory){
        noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        Note note;
        note = noteHistory.get(noteHistory.size()-2);
        noteHistory.removeLast();
        return noteRepository.save(note);
    }

    /**
     * Adds new collections to the note-collection relation on the database.
     * @param note The note with updated values for the collection list.
     * @return The updated note that is saved.
     */
    public Note updateCollections(Note note) {
        return noteRepository.save(note);
    }
}
