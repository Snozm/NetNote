package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id") //annotation which prevents deep nesting
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String title;
    private String text;


    @ManyToMany
    @JoinTable(
            name = "l_note_contains_file",
            joinColumns = @JoinColumn(name = "note_id"),
            inverseJoinColumns = @JoinColumn(name = "file_id")
    )
    private List<File> files;

    @ManyToMany
    @JoinTable(
            name = "l_note_has_tag",
            joinColumns = @JoinColumn(name = "note_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;

    @ManyToMany(mappedBy = "notes")
    private List<NoteCollection> collections;

    protected Note() {

    }

    /**
     * Constructor for Note.
     * @param title Note title.
     * @param text Note text content.
     */
    public Note(String title, String text) {
        this.title = title;
        this.text = text;
        this.files = new ArrayList<>();
        this.tags = new HashSet<>();
        this.collections = new ArrayList<>();
    }

    /**
     * Getter for note id.
     * @return Existing note id.
     */
    public long getId() {
        return id;
    }

    /**
     * Setter for note id.
     * @param id New note id.
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Getter for note title.
     * @return Existing note title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Setter for note title.
     * @param title New note title.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Getter for note text content.
     * @return Existing note text content.
     */
    public String getText() {
        return text;
    }

    /**
     * Setter for note text content.
     * @param text New note text content.
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Getter for note files.
     * @return Existing note files.
     */
    public List<File> getFiles() {
        return files;
    }

    /**
     * Adds a file to the file list of a note.
     * @param file The file to add.
     */
    public void addFile(File file) {
        files.add(file);
    }

    /**
     * Removes a file from the file list of a note.
     * @param file The file to remove.
     */
    public void removeFile(File file) {
        files.remove(file);
    }

    /**
     * Getter for all tags of a note.
     * @return Set with all tags.
     */
    public Set<Tag> getTags() {
        return tags;
    }

    /**
     * Adds a tag to the set of tags of a note.
     * @param tag The tag to add.
     */
    public void addTag(Tag tag) {
        tags.add(tag);
    }

    /**
     * Removes a tag from the set of tags of a note.
     * @param tag The tag to remove.
     */
    public void removeTag(Tag tag) {
        tags.remove(tag);
    }

    /**
     * Getter for all collections of a note.
     * @return List with all collections of the note.
     */
    public List<NoteCollection> getCollections() {
        return collections;
    }

    /**
     * Adds a collection to the collection list of a note.
     * @param collection The collection to add.
     */
    public void addCollection(NoteCollection collection) {
        collections.add(collection);
    }

    /**
     * Removes a collection from the collection list of a note.
     * @param collection The collection to remove.
     */
    public void removeCollection(NoteCollection collection) {
        collections.remove(collection);
    }

    /**
     * Equals method for Note.
     * @param obj Object to compare note to.
     * @return Boolean.
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * Hashcode method for Note.
     * @return Hashcode.
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * To String method for Note.
     * @return Note in String format.
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
