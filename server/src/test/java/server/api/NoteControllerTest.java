package server.api;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import server.services.UpdateNoteService;
import server.database.NoteRepository;

import java.util.Arrays;
import java.util.List;
import server.api.Exceptions.NoteNotFoundException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

//@WebMvcTest(NoteController.class)
public class NoteControllerTest {

    @InjectMocks
    private NoteController noteController;

    @Mock
    private UpdateNoteService updateNoteService;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private List<Note> noteHistory;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(noteController, "updateNoteService", updateNoteService);
        ReflectionTestUtils.setField(noteController, "noteHistory", noteHistory);
        //setField uses spring framework testing, couldn't find any other way to implement
        //the AutoWired updateNoteService directly with Mockito (with normal spring WebMvcTest is working properly)
    }

    @Test
    public void mocksAreInitializedTest() {
        assertNotNull(noteController);
        assertNotNull(updateNoteService);
    }

    @Test
    public void createNoteTest() {
        Note note = new Note("Test", "Test if the controller adds notes to the server correctly");
        when(noteRepository.save(note)).thenReturn(note);

        noteController.createNote(note);

        verify(noteRepository, times(1)).save(note);
    }

    @Test
    public void deleteNoteTest() {
        Note note = new Note("Test", "Test if notes are deleted from the server correctly.");
        when(noteRepository.findByTitle("Test")).thenReturn(Optional.of(note));
        doNothing().when(noteRepository).delete(note);

        noteController.deleteNote("Test");

        verify(noteRepository, times(1)).findByTitle("Test");
        verify(noteRepository, times(1)).delete(note);
    }

//    @Test
//    public void updateNoteByTitleTest() {
//        Note note = new Note("Test", "Old Text");
//        when(noteRepository.findByTitle("Test")).thenReturn(Optional.of(note));
//
//        noteController.updateNoteByTitle("Test", "New Text");
//
//        verify(noteRepository, times(1)).findByTitle("Test");
//        verify(updateNoteService, times(1)).updateNote(note, "Test", "New Text");
//    }

    @Test
    public void updateNoteTest_success() {
        Note note = new Note("Old Title", "Old Text");
        note.setId(1L);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));

        noteController.updateNote("New Title", "New Text", 1L);

        verify(noteRepository, times(1)).findById(1L);
        verify(updateNoteService, times(1)).updateNoteContent(1L, "New Text");
        verify(updateNoteService, times(1)).updateNoteTitle(1L, "New Title");
    }

    @Test
    public void updateNoteTest_noteNotFound() {
        when(noteRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(NoteNotFoundException.class, () -> noteController.updateNote("New Title", "New Text", 1L));

        assertThat(exception.getMessage()).isEqualTo("Could not find note with id 1");

        verify(noteRepository, times(1)).findById(1L);
        verify(updateNoteService, never()).updateNoteContent(anyLong(), anyString());
        verify(updateNoteService, never()).updateNoteTitle(anyLong(), anyString());
    }

//    @Test
//    public void updateNoteContentTest() {
//        Note note = new Note("Test", "Old Text");
//        note.setId(1L);
//        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
//        when(updateNoteService.updateNoteContent(1L, "Old Text")).thenReturn(note);
//
//        ResponseEntity<Note> updatedNote = noteController.updateNoteContent(1L, "Updated Content");
//
//        verify(updateNoteService, times(1)).updateNoteContent(1L, "Updated Content");
//        assertThat(updatedNote).isNotNull();
//        assertThat(updatedNote.getStatusCode()).isEqualTo(HttpStatus.OK);
//    }
//
//    @Test
//    public void updateNoteTitleTest() {
//        Note note = new Note("Old Title", "Text");
//        note.setId(1L);
//        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
//        when(updateNoteService.updateNoteTitle(1L, "Old Title")).thenReturn(note);
//
//        ResponseEntity<Note> updatedNote = noteController.updateNoteTitle(1L, "New Title");
//
//        verify(updateNoteService, times(1)).updateNoteTitle(1L, "New Title");
//        assertThat(updatedNote).isNotNull();
//        assertThat(updatedNote.getStatusCode()).isEqualTo(HttpStatus.OK);
//    }

//    @Test
//    public void undoLastUpdateTest() {
//        Note note = new Note("Test", "Old Text");
//        note.setId(1L);
//        Note currentNote = new Note("Current Title", "Current Text");
//        currentNote.setId(1L);
//        noteHistory.add(note);
//        noteHistory.add(currentNote);
//        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
//        when(updateNoteService.resetNote(1L, noteHistory)).thenReturn(note);
//
//        ResponseEntity<Note> updatedNote = noteController.undoLastUpdate(1L);
//
//        verify(updateNoteService, times(1)).resetNote(1L, noteHistory);
//        assertThat(updatedNote).isNotNull();
//        assertThat(updatedNote.getStatusCode()).isEqualTo(HttpStatus.OK);
//    }

    @Test
    public void getNoteTest() {
        Note note = new Note("Test", "Text");
        note.setId(1L);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));

        Note retrievedNote = noteController.getNote(1L).orElseThrow(
                () -> new AssertionError("Not existent"));

        verify(noteRepository, times(1)).findById(1L);
        assertEquals(note, retrievedNote);
    }

    @Test
    public void getNoteByTitleTest() {
        Note note = new Note("Test", "Text");
        when(noteRepository.findByTitle("Test")).thenReturn(Optional.of(note));

        Note retrievedNote = noteController.getNoteByTitle("Test");

        verify(noteRepository, times(2)).findByTitle("Test");
        assertEquals(note, retrievedNote);
    }

    @Test
    public void getLatestIdTest() {
        when(noteRepository.getMaxId()).thenReturn(Optional.of(5L));

        long latestId = noteController.getLatestId();

        verify(noteRepository, times(2)).getMaxId();
        assertEquals(5L, latestId);
    }

    @Test
    public void getNoteByTitleContainingTest() {
        Note note1 = new Note("Test1", "Text");
        Note note2 = new Note("Test2", "Text");
        when(noteRepository.findByTitleContaining("Test")).thenReturn(Arrays.asList(note1, note2));

        List<Note> notes = noteController.getNoteByTitleContaining("Test");

        verify(noteRepository, times(1)).findByTitleContaining("Test");
        assertEquals(2, notes.size());
    }

    @Test
    public void getNoteByTextContainingTest() {
        Note note1 = new Note("Test1", "Sample text");
        Note note2 = new Note("Test2", "Different sample text");
        when(noteRepository.findByTextContaining("sample")).thenReturn(Arrays.asList(note1, note2));

        List<Note> notes = noteController.getNoteByTextContaining("sample");

        verify(noteRepository, times(1)).findByTextContaining("sample");
        assertEquals(2, notes.size());
    }

    @Test
    public void getAllNotesTest() {
        Note note1 = new Note("Test1", "Text");
        Note note2 = new Note("Test2", "Text");
        when(noteRepository.findAll()).thenReturn(Arrays.asList(note1, note2));

        List<Note> notes = noteController.getAllNotes();

        verify(noteRepository, times(1)).findAll();
        assertEquals(2, notes.size());
    }
}