package server;

import commons.Note;
import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.NoteRepository;
import server.database.TagRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UpdateNoteService {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private TagRepository tagRepository;

    /**
     * Constructor of the update note service
     * @param noteRepository - the note repository that will be used
     */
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
        System.out.println(id);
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

    /**
     * Adds the tag to the note content as a html link
     * @param noteId - Id of the note that will have the tag added
     * @param tagId - Id of the tag that will be added
     * @return - Returns the new note and saved the changes in to noterepo
     */
    public Note addTag(Long noteId, Long tagId){
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        String text = note.getText() + tag.toLink();
        note.setText(text);
        note.addTag(tag);
        tag.addNote(note);
        tagRepository.save(tag);
        return noteRepository.save(note);
    }
}
