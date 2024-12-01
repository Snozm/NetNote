package server.api;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;

import commons.Note;

public class NoteControllerTest {
    private NoteController noteController;
    private TestNoteRepository noteRepository;
    @BeforeEach
    public void setUp() {
        noteRepository = new TestNoteRepository();
        noteController = new NoteController(noteRepository);
    }
}
