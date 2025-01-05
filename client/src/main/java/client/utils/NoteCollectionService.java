package client.utils;

import commons.NoteCollection;
import org.jvnet.hk2.annotations.Service;


@Service
public class NoteCollectionService {
    private final NoteCollectionServerUtils noteCollectionServerUtils = new NoteCollectionServerUtils();

    public void createCollection(String title) {
        var collection = new NoteCollection(title, false);
        noteCollectionServerUtils.createCollection(collection);
    }

    public void deleteCollection(long id) {
        noteCollectionServerUtils.deleteCollection(id);
    }

    public void addNoteToCollection(long id, String title) {
        noteCollectionServerUtils.addNoteToCollection(id, title);
    }

    public void addCollectionToNote(long id, String title) {
        noteCollectionServerUtils.addCollectionToNote(id, title);
    }

}
