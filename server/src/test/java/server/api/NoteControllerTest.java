package server.api;

import org.junit.jupiter.api.BeforeEach;

import commons.Note;
import org.junit.jupiter.api.Test;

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
        Note note = new Note("Test", "This is a test to test if the controller adds notes to the server");
        noteController.createNote(note);
        assertTrue(noteRepository.calledMethods.contains("save"));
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
