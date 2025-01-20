package server.api;

import commons.Note;
import commons.NoteCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import server.services.NoteCollectionService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class NoteCollectionControllerTest {

    @InjectMocks
    private NoteCollectionController noteCollectionController;

    @Mock
    private NoteCollectionService noteCollectionService;


    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void mocksAreWorking(){
        assertNotNull(noteCollectionController);
        assertNotNull(noteCollectionService);
    }

    @Test
    public void createNoteCollectionTest() {
        NoteCollection collection = new NoteCollection("Test Collection", false);
        when(noteCollectionService.createNoteCollection(collection)).thenReturn(collection);

        ResponseEntity<NoteCollection> response = noteCollectionController.createNoteCollection(collection);

        verify(noteCollectionService, times(1)).createNoteCollection(collection);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(collection);
    }

    @Test
    public void getAllNoteCollectionsTest() {
        List<NoteCollection> collections = List.of(
                new NoteCollection("Collection1", false),
                new NoteCollection("Collection2", true)
        );
        when(noteCollectionService.getAllNoteCollections()).thenReturn(collections);

        ResponseEntity<List<NoteCollection>> response = noteCollectionController.getAllNoteCollections();

        verify(noteCollectionService, times(1)).getAllNoteCollections();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    public void getNoteCollectionTestSuccess() {
        NoteCollection collection = new NoteCollection("Test Collection", true);
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.of(collection));

        ResponseEntity<Optional<NoteCollection>> response = noteCollectionController.getNoteCollection(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertTrue(response.getBody().isPresent());
        assertThat(response.getBody().get()).isEqualTo(collection);
    }

    @Test
    public void getNoteCollectionTestNotFound() {
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.empty());

        ResponseEntity<Optional<NoteCollection>> response = noteCollectionController.getNoteCollection(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void deleteNoteCollectionTestSuccess() {
        NoteCollection collection = new NoteCollection("Test Collection", false);
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.of(collection));

        ResponseEntity<String> response = noteCollectionController.deleteNoteCollection(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, times(1)).deleteNoteCollection(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("deleted successfully");
    }

    @Test
    public void deleteNoteCollectionTestNotFound() {
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.empty());

        ResponseEntity<String> response = noteCollectionController.deleteNoteCollection(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, never()).deleteNoteCollection(anyLong());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void makeDefaultTestSuccess() {
        NoteCollection collection = new NoteCollection("Test Collection", false);
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.of(collection));

        ResponseEntity<String> response = noteCollectionController.makeDefault(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, times(1)).makeNoteCollectionDefault(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("is now default");
    }

    @Test
    public void makeDefaultTestNotFound() {
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.empty());

        ResponseEntity<String> response = noteCollectionController.makeDefault(1L);

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, never()).makeNoteCollectionDefault(anyLong());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void makeNotDefaultSuccess() {
        long collectionId = 1L;
        NoteCollection collection = new NoteCollection("Default Collection", true);
        collection.setId(collectionId);

        when(noteCollectionService.getNoteCollection(collectionId))
                .thenReturn(Optional.of(collection));

        ResponseEntity<String> response = noteCollectionController.makeNotDefault(collectionId);

        verify(noteCollectionService).makeNoteCollectionNotDefault(collectionId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Collection: Default Collection is no longer default.", response.getBody());
    }

    @Test
    void makeNotDefaultNotFound() {
        long collectionId = 1L;

        when(noteCollectionService.getNoteCollection(collectionId))
                .thenReturn(Optional.empty());

        ResponseEntity<String> response = noteCollectionController.makeNotDefault(collectionId);

        verify(noteCollectionService, never()).makeNoteCollectionNotDefault(collectionId);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("There is no default collection with id: 1.", response.getBody());
    }



    @Test
    public void changeCollectionTitleTestSuccess() {
        NoteCollection collection = new NoteCollection("Old Title", false);
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.of(collection));

        ResponseEntity<String> response = noteCollectionController.changeCollectionTitle(1L, "New Title");

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, times(1)).changeCollectionTitle(1L, "New Title");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Collection title changed successfully");
    }

    @Test
    public void changeCollectionTitleTestNotFound() {
        when(noteCollectionService.getNoteCollection(1L)).thenReturn(Optional.empty());

        ResponseEntity<String> response = noteCollectionController.changeCollectionTitle(1L, "New Title");

        verify(noteCollectionService, times(1)).getNoteCollection(1L);
        verify(noteCollectionService, never()).changeCollectionTitle(anyLong(), anyString());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void addNoteToCollectionTest() {
        Note note = new Note("Test", "This is a test note...");
        NoteCollection collection = new NoteCollection("Test Collection", false);
        collection.addNote(note);

        ResponseEntity<String> response = noteCollectionController.addNoteToCollection(collection);

        verify(noteCollectionService, times(1)).addNoteToCollection(collection);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Collection updated successfully");
    }
}

