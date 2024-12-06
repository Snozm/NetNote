package server;

import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.NoteRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UpdateNoteService {

    @Autowired
    private NoteRepository noteRepository;

    public void updateNote(Note note, String title, String text) {
        note.setText(text);
        note.setTitle(title);
        noteRepository.save(note);
    }

    public Note updateNoteContent(Long id, String text){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note.setText(text);
        return noteRepository.save(note);
    }

    public Note updateNoteTitle(Long id, String title){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note.setTitle(title);
        return noteRepository.save(note);
    }

    public Note resetNote(Long id, List<Note> noteHistory){
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note = noteHistory.get(noteHistory.size()-2);
        noteHistory.remove(noteHistory.size()-1);
        return noteRepository.save(note);
    }
}
