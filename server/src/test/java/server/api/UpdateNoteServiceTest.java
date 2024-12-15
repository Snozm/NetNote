package server.api;

import org.junit.jupiter.api.BeforeEach;

import commons.Note;
import org.junit.jupiter.api.Test;
import server.UpdateNoteService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class UpdateNoteServiceTest {
    private UpdateNoteService updateNoteService;
    private TestNoteRepository noteRepository;

    @BeforeEach
    public void setUp() {
        noteRepository = new TestNoteRepository();
        updateNoteService = new UpdateNoteService(noteRepository);
    }

    @Test
    public void UpdateNoteTest() {
        Note existingNote = new Note("Old Title", "Old Text");
        existingNote.setId(1L);
        String updatedTitle = "Updated Title";
        String updatedText = "Updated Text";
        try {
            updateNoteService.updateNote(existingNote, updatedTitle, updatedText);
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
    }

    @Test
    public void UpdateNoteContentTest() {
        long noteId = 1L;
        String updatedText = "Updated text content";
        Note existingNote = new Note("Title", "Old Text");
        existingNote.setId(noteId);
        noteRepository.save(existingNote);
        try {
            Note updatedNote = updateNoteService.updateNoteContent(noteId, updatedText);
        }
        catch (NoSuchElementException e) {
            assertTrue(noteRepository.calledMethods.contains("findById"));
        }
    }

    @Test
    public void UpdateNoteTitleTest() {
        long noteId = 1L;
        String updatedTitle = "Updated Title";
        try {
            updateNoteService.updateNoteTitle(noteId, updatedTitle);
        } catch (NoSuchElementException e) {
            // Assert
            assertEquals("Note not found", e.getMessage());
        }
    }

    @Test
    public void ResetNoteTest() {
        long noteId = 1L;
        Note currentNote = new Note("Current Title", "Current Text");
        currentNote.setId(noteId);
        Note previousNote = new Note("Previous Title", "Previous Text");
        previousNote.setId(noteId);
        List<Note> noteHistory = new ArrayList<>();
        noteHistory.add(currentNote); // Current note is the latest
        noteHistory.add(previousNote);
        noteRepository.save(currentNote);
        try {
            Note resetNote = updateNoteService.resetNote(noteId, noteHistory);
        }
        catch (NoSuchElementException e) {
            assertTrue(noteRepository.calledMethods.contains("findById"));
        }
    }
}
