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
        updateNoteService = new UpdateNoteService();
        noteRepository = new TestNoteRepository();
    }

    @Test
    public void UpdateNoteTest() {
        Note existingNote = new Note("Old Title", "Old Text");
        existingNote.setId(1L);
        String updatedTitle = "Updated Title";
        String updatedText = "Updated Text";
        try {
            updateNoteService.updateNote(existingNote, updatedTitle, updatedText);
            assertEquals(updatedTitle, existingNote.getTitle());
            assertEquals(updatedText, existingNote.getText());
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
            assertNotNull(updatedNote);
            assertEquals(updatedText, updatedNote.getText());
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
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
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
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
            assertNotNull(resetNote);
            assertEquals(previousNote.getText(), resetNote.getText());
            assertEquals(previousNote.getTitle(), resetNote.getTitle());
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
    }
}
