import client.utils.NoteServerUtils;
import client.utils.NoteService;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NoteServiceTest {
    // TODO: test the NoteService file, now the business logic is separated from the UI logic
    private NoteServerUtils noteServerUtils;
    private NoteService noteService;

    @BeforeEach
    public void setUp() {
        noteServerUtils = new NoteServerUtils();
        noteService = new NoteService(noteServerUtils);
    }

    @Test
    public void titlesFromNotesTest(){
        List<Note> notes = new ArrayList<>();
        notes.add(new Note("Test1", "Hello test note 1!"));
        notes.add(new Note("Test2", "Hello test note 2!"));
        notes.add(new Note("Test3", "Hello test note 3!"));
        List<String> titles = new ArrayList<>();
        titles.add("Test1");
        titles.add("Test2");
        titles.add("Test3");
        assertEquals(titles, noteService.getTitlesOfNoteList(notes));
    }
}