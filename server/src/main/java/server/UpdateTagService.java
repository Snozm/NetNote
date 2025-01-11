package server;

import commons.Note;
import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.TagRepository;

import java.util.HashSet;
import java.util.NoSuchElementException;

@Service
public class UpdateTagService {

    @Autowired
    private TagRepository tagRepository;

    /**
     * Updates the name of the tag and stores the change in the tag repo
     * @param id - Id of the tag that needs to be changed
     * @param name - New name of the tag
     * @return - Returns the changed tag and saves it in the tagrepo
     */
    public Tag updateTagName(Long id, String name){
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
        tag.setName(name);
        return tagRepository.save(tag);
    }

    /**
     * Gets all the notes that have this tag in its content
     * @param id - The id of the tag selected
     * @return - Returns the list of notes that contain this tag
     */
    public HashSet<Note> getNotes(Long id){
        var tag = tagRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
        return tag.getNotes();
    }


}
