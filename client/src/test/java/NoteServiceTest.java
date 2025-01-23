import client.utils.NoteServerUtils;
import client.utils.NoteService;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NoteServiceTest {
    // TODO: test the NoteService file, now the business logic is separated from the UI logic
    private NoteService noteService;
    private NoteServerUtils mockNoteServerUtils;

    @BeforeEach
    public void setUp() {
        mockNoteServerUtils = Mockito.mock(NoteServerUtils.class);
        noteService = new NoteService(mockNoteServerUtils);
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