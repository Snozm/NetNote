package server.api;

import commons.NoteCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import server.database.NoteCollectionRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/note-collections")
public class NoteCollectionController {

    @Autowired
    private NoteCollectionRepository noteCollectionRepository;

    /**
     * saves a new notecollection in the database
     * @param noteCollection - the notecollection that needs to be saved
     * @return - returns the notecollection that was saved
     */
    @PostMapping
    public NoteCollection createNoteCollection(@RequestBody NoteCollection noteCollection) {
        return noteCollectionRepository.save(noteCollection);
    }

    /**
     * gets all the notecollections saved in the database
     * @return - returns all the notecollections
     */
    @GetMapping
    public List<NoteCollection> getAllNoteCollections() {
        return noteCollectionRepository.findAll();
    }

    /**
     * get a notecollection with a certain id
     * @param id - the id of the notecollection that is being requested
     * @return - returns the notecollection with the id
     */
    @GetMapping("/{id}")
    public Optional<NoteCollection> getNoteCollectionById(@PathVariable long id) {
        return noteCollectionRepository.findById(id);
    }
}
