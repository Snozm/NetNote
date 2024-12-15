package server.api;

import org.junit.jupiter.api.BeforeEach;

import commons.Note;
import org.junit.jupiter.api.Test;
import server.api.Exceptions.NoteNotFoundException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    public void getAllNotesTest() {
        Note note = new Note("Test", "This is a test note to check if all notes are retrieved from the server correctly.");
        Note note2 = new Note("Test", "This is a test note to check if all notes are retrieved from the server correctly.");
        noteController.createNote(note);
        noteController.createNote(note2);
        List<Note> testNoteList = new ArrayList<>();
        assertEquals(testNoteList, noteController.getAllNotes());
    }
}
