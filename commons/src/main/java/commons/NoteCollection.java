package commons;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id") //annotation which prevents deep nesting
@Entity
public class NoteCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String title;
    private boolean isDefault;

    @ManyToMany
    @JoinTable(
            name = "l_collection_contains_note",
            joinColumns = @JoinColumn(name = "col_id"),
            inverseJoinColumns = @JoinColumn(name = "note_id")
    )
    private List<Note> notes;

    protected NoteCollection() {}

    /**
     * Constructor for a note collection.
     * @param title Note collection title.
     * @param isDefault Note collection default boolean.
     */
    public NoteCollection(String title, boolean isDefault) {
        this.title = title;
        this.isDefault = isDefault;
        this.notes = new ArrayList<>();
    }

    /**
     * Getter for note collection id.
     * @return Existing note collection id.
     */
    public long getId() {
        return id;
    }

    /**
     * Setter for note collection id.
     * @param id New note collection id.
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Getter for note collection title.
     * @return Existing note collection title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Setter for note collection title.
     * @param title New note collection title.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Getter for note collection's is default boolean.
     * @return Current isDefault boolean.
     */
    public boolean isDefault() {
        return isDefault;
    }

    /**
     * Extra getter for isDefault.
     * Needed for the findByIsDefaultTrue method in the note collection repository.
     * @return Current isDefault boolean.
     */
    public boolean getIsDefault() {
        return isDefault;
    }

    /**
     * Sets isDefault of a note collection to true.
     */
    public void setDefault() {
        this.isDefault = true;
    }

    /**
     * Sets isDefault of a note collection to false.
     */
    public void setNotDefault() {
        this.isDefault = false;
    }

    /**
     * Getter for all notes in a note collection.
     * @return Existing notes in the note collection.
     */
    public List<Note> getNotes() {
        return notes;
    }

    /**
     * Adds a note to the note list of a note collection.
     * @param note The note to add.
     */
    public void addNote(Note note) {
        notes.add(note);
    }

    /**
     * Removes a note from the note list of a note collection.
     * @param note The note to remove.
     */
    public void removeNote(Note note) {
        notes.remove(note);
    }

    /**
     * Equals method for note collection.
     * @param obj Object to compare note collection to.
     * @return Boolean.
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * Hashcode method for note collection.
     * @return Hashcode.
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * To String method for note collection.
     * @return Note collection in String format.
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
