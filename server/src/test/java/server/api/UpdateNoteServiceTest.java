package server.api;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import server.services.UpdateNoteService;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UpdateNoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private UpdateNoteService updateNoteService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void updateNoteTest() {
        Note existingNote = new Note("Old Title", "Old Text");
        existingNote.setId(1L);
        String updatedTitle = "Updated Title";
        String updatedText = "Updated Text";
        when(noteRepository.findById(1L)).thenReturn(Optional.of(existingNote));

        updateNoteService.updateNote(existingNote, updatedTitle, updatedText);

        assertNotNull(existingNote);
        assertEquals(updatedTitle, existingNote.getTitle());
        assertEquals(updatedText, existingNote.getText());
        verify(noteRepository).save(existingNote);
    }

    @Test
    public void updateNoteContentTest() {
        long noteId = 1L;
        String updatedText = "Updated text content";
        Note existingNote = new Note("Title", "Old Text");
        existingNote.setId(noteId);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(existingNote));

        updateNoteService.updateNoteContent(noteId, updatedText);

        assertNotNull(existingNote);
        assertEquals(updatedText, existingNote.getText());
        verify(noteRepository).save(existingNote);
    }

    @Test
    public void updateNoteContentTest_NoteNotFound() {
        long noteId = 1L;
        String updatedText = "Updated text content";

        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> updateNoteService.updateNoteContent(noteId, updatedText));
    }

    @Test
    public void updateNoteTitleTest() {
        long noteId = 1L;
        String updatedTitle = "Updated Title";
        Note existingNote = new Note("Old Title", "Text");
        existingNote.setId(noteId);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(existingNote));

        updateNoteService.updateNoteTitle(noteId, updatedTitle);

        assertNotNull(existingNote);
        assertEquals(updatedTitle, existingNote.getTitle());
        verify(noteRepository).save(existingNote);
    }

    @Test
    public void updateNoteTitleTest_NoteNotFound() {
        long noteId = 1L;
        String updatedTitle = "Updated Title";

        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> updateNoteService.updateNoteTitle(noteId, updatedTitle));
    }

    @Test
    public void resetNoteTest() {
        long noteId = 1L;
        Note previousNote = new Note("Previous Title", "Previous Text");
        previousNote.setId(noteId);
        Note currentNote = new Note("Current Title", "Current Text");
        currentNote.setId(noteId);
        List<Note> noteHistory = new ArrayList<>();
        noteHistory.add(previousNote);
        noteHistory.add(currentNote);

        when(noteRepository.findById(noteId)).thenReturn(Optional.of(previousNote));

        updateNoteService.resetNote(noteId, noteHistory);

        assertEquals(1, noteHistory.size());
        assertEquals("Previous Title", previousNote.getTitle());
        verify(noteRepository).save(previousNote);
    }

    @Test
    public void resetNoteTest_NoteNotFound() {
        long noteId = 1L;
        Note previousNote = new Note("Previous Title", "Previous Text");
        previousNote.setId(noteId);
        List<Note> noteHistory = List.of(previousNote);

        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> updateNoteService.resetNote(noteId, noteHistory));
    }
}