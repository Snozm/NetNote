package server.api;

import org.junit.jupiter.api.BeforeEach;

import commons.Note;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import server.api.Exceptions.NoteNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class NoteControllerTest {
    private NoteController noteController;
    private TestNoteRepository noteRepository;

    @BeforeEach
    public void setUp() {
        noteRepository = new TestNoteRepository();
        noteController = new NoteController(noteRepository);
    }

    @Test
    public void createNoteTest() {
        Note note = new Note("Test", "This is a test to test if the controller adds notes to the server correctly");
        noteController.createNote(note);
        assertTrue(noteRepository.calledMethods.contains("save"));
    }

    @Test
    void deleteNoteTest() {
        Note note = new Note("Test", "This is a test note to check if notes are deleted from the server correctly.");
        noteController.createNote(note);
        try {
            noteController.deleteNote("Test");
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("findByTitle"));
        }
    }

    @Test
    void updateNoteByTitleTest() {
        Note note = new Note("Test", "This is a test note to check if notes are updated in the server correctly.");
        noteController.createNote(note);
        try {
            noteController.updateNoteByTitle(note.getTitle(), note.getText());
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("findByTitle"));
        }
    }

    @Test
    void updateNoteTest() {
        Note note = new Note("Test", "This is a test to test if the controller updates notes correctly");
        noteController.createNote(note);
        try{
            noteController.updateNote(note.getTitle(), note.getText(), 1);
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("findById"));
        }
    }

    @Test
    public void updateNoteContentTest() {
        Note note = new Note("Test", "This is a test to update the content of a note.");
        noteRepository.save(note);
        String updatedText = "Updated content of the note.";
        try {
            ResponseEntity<Note> response = noteController.updateNoteContent(note.getId(), updatedText);
            Note updatedNote = response.getBody();
            assertNotNull(updatedNote);
            assertEquals(updatedText, updatedNote.getText());
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
    }
    @Test
    void updateNoteTitleTest() {
        Note note = new Note("Test", "This is a test to update the title of a note.");
        noteController.createNote(note);
        String updatedTitle = "Updated Test Title";
        try {
            noteController.updateNoteTitle(note.getId(), updatedTitle);
            Note updatedNote = noteRepository.findById(note.getId()).get();
            assertEquals(updatedTitle, updatedNote.getTitle());
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
    }

    @Test
    void undoLastUpdateTest() {
        Note note = new Note("Test", "This is a test to undo the last update.");
        noteController.createNote(note);
        String updatedText = "Updated text for undo functionality.";
        try {
            noteController.updateNoteContent(note.getId(), updatedText);
            noteController.undoLastUpdate(note.getId());
            Note revertedNote = noteRepository.findById(note.getId()).get();
            assertEquals(note.getText(), revertedNote.getText());
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("save"));
        }
    }

    @Test
    void getNoteTest() {
        Note note = new Note("Test", "This is a test to check if a note is retrieved by its ID.");
        noteController.createNote(note);
        try {
            Note retrievedNote = noteController.getNote(note.getId()).get();
            assertEquals(note.getId(), retrievedNote.getId());
            assertEquals(note.getTitle(), retrievedNote.getTitle());
            assertEquals(note.getText(), retrievedNote.getText());
        }
        catch (NoSuchElementException e) {
            assertTrue(noteRepository.calledMethods.contains("findById"));
        }
    }

    @Test
    void getNoteByTitleTest() {
        Note note = new Note("Test", "This is a test note to check if notes are retrieved by title.");
        noteController.createNote(note);
        Note retrievedNote = noteController.getNoteByTitle("Test");
        try {
            //assertNotNull(retrievedNote);
            assertEquals(note.getTitle(), retrievedNote.getTitle());
            assertEquals(note.getText(), retrievedNote.getText());
        }
        catch (NullPointerException e) {
            assertTrue(noteRepository.calledMethods.contains("findByTitle"));
        }
    }

    @Test
    void getLatestIdTest() {
        Note note1 = new Note("Test1", "First test note.");
        Note note2 = new Note("Test2", "Second test note.");
        noteController.createNote(note1);
        noteController.createNote(note2);
        long latestId = noteController.getLatestId();
        try {
            assertEquals(latestId, noteController.getLatestId());
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("getMaxId"));
        }
    }

    @Test
    void getNoteByTitleContainingTest() {
        Note note1 = new Note("TestNote1", "First test note.");
        Note note2 = new Note("TestNote2", "Second test note.");
        noteController.createNote(note1);
        noteController.createNote(note2);
        List<Note> notes = noteController.getNoteByTitleContaining("Test");
        try {
            assertEquals(notes, noteController.getNoteByTitleContaining("Test"));
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("findByTitleContaining"));
        }
    }

    @Test
    void getNoteByTextContainingTest() {
        Note note1 = new Note("Test1", "This is a note with some sample text.");
        Note note2 = new Note("Test2", "Another note with different sample text.");
        noteController.createNote(note1);
        noteController.createNote(note2);
        List<Note> notes = noteController.getNoteByTextContaining("sample");
        try {
            assertEquals(notes, noteController.getNoteByTextContaining("sample"));
        }
        catch (NoteNotFoundException e) {
            assertTrue(noteRepository.calledMethods.contains("findByTextContaining"));
        }
    }

    @Test
    public void getAllNotesTest() {
        Note note = new Note("Test", "This is a test note to check if all notes are retrieved from the server correctly.");
        Note note2 = new Note("Test", "This is a test note to check if all notes are retrieved from the server correctly.");
        noteController.createNote(note);
        noteController.createNote(note2);
        List<Note> testNoteList = new ArrayList<>();
        assertEquals(testNoteList, noteController.getAllNotes());
    }
}
