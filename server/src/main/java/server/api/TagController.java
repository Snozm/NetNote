package server.api;

import commons.Note;
import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.UpdateTagService;
import server.database.TagRepository;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("api/tags")
public class TagController {

    @Autowired
    private UpdateTagService updateTagService;
    private TagRepository tagRepository;

    /**
     * Constructor for the TagController
     * @param tagRepository - the tag repository where all tags are stored
     */
    public TagController(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    /**
     * adds a tag to the tagrepository database
     * @param tag - the tag to add
     * @return - returns the saved tag
     */
    @PostMapping("/createTag")
    public Tag createTag(@RequestBody Tag tag) {
        return tagRepository.save(tag);
    }

    /**
     * gets all the tags of the tagrepository database
     * @return - returns all the tags stored in the database
     */
    @GetMapping
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    /**
     * gets the tag with id, that is saved on the tagrepository database
     * @param id - the id of the tag that is requested
     * @return - returns the tag with the id
     */
    @GetMapping("/{id}")
    public Optional<Tag> getTag(@PathVariable long id) {
        return tagRepository.findById(id);
    }

    /**
     * deletes the tag with id, that is saved on the tagrepository database
     * @param id - the id of the tag that needs to be deleted
     */
    @DeleteMapping("/{id}")
    public void deleteTagById(@PathVariable Long id) {
        tagRepository.deleteById(id);
    }

    /**
     * Returns all the notes that have the specified tag in its content
     * @param id - The id of the tag selected
     * @return - Returns the list of all notes that have this tag
     */
    @GetMapping("/getAllNotes/{id}")
    public ResponseEntity<HashSet<Note>> getNotes(@PathVariable Long id){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(updateTagService.getNotes(id));
    }

    /**
     * Updates the name of the id, and also of all the instances in other notes where this tag is used
     * @param id - The id of the tag that will be updated
     * @param name - The new name of the tag
     * @return - Returns the ResponseEntity signaling a (un)succesfull operation
     */
    @PatchMapping("/updateName/{id}")
    public ResponseEntity<Tag> updateName(@PathVariable Long id, @RequestBody String name){
        if(id == null){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(updateTagService.updateTagName(id, name));
    }
}