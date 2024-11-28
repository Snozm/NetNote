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

    @PostMapping
    public NoteCollection createNoteCollection(@RequestBody NoteCollection noteCollection) {
        return noteCollectionRepository.save(noteCollection);
    }

    @GetMapping
    public List<NoteCollection> getAllNoteCollections() {
        return noteCollectionRepository.findAll();
    }

    @GetMapping("/{id}")
    public Optional<NoteCollection> getNoteCollectionById(@PathVariable long id) {
        return noteCollectionRepository.findById(id);
    }
}
