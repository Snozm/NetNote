package server.api;

import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import server.database.TagRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/tags")
public class TagController {

    @Autowired
    private TagRepository tagRepository;

    /**
     * adds a tag to the tagrepository database
     * @param tag - the tag to add
     * @return - returns the saved tag
     */
    @PostMapping
    public Tag createTag(Tag tag) {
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
}