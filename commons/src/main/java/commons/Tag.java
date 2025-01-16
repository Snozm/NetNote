package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.HashSet;

@Entity
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;

    protected Tag() {

    }

    /**
     * Constructor of a tag.
     * @param name The tag name.
     */
    public Tag(String name) {
        this.name = name;
        this.notes = new HashSet<>();
    }

    @ManyToMany(mappedBy = "tags")
    private HashSet<Note> notes;

    /**
     * Getter for tag id.
     * @return Existing tag id.
     */
    public long getId() {
        return id;
    }

    /**
     * Setter for tag id.
     * @param id New tag id.
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Getter for tag name.
     * @return Existing tag name.
     */
    public String getName() {
        return name;
    }

    /**
     * Setter for tag name.
     * @param name New tag name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Equals method for tag.
     * @param obj Object to compare to tag.
     * @return Boolean.
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * Hashcode method for tag.
     * @return Hashcode.
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * To String method for tag.
     * @return Tag in String format.
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }

    /**
     * Getter for all notes that have this tag.
     * @return Set of notes.
     */
    @ManyToMany
    public HashSet<Note> getNotes(){
        return notes;
    }

    /**
     * Returns the tag in a custom link format, making it clickable and referring to
     * the getNotes method in the TagController
     * @return - The link format for returning all notes with this tag
     */
    public String toLink(){
        return "<a href=\"https://server.nl/getAllNotes/" + id + ">#" + name + "</a>";
    }

    /**
     * Add a note to this tag.
     * @param note The note to add.
     */
    public void addNote(Note note){
        notes.add(note);
    }
}
