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

    public Tag(String name) {
        this.name = name;
        this.notes = new HashSet<>();
    }

    @ManyToMany(mappedBy = "tags")
    private HashSet<Note> notes;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }

    @ManyToMany
    public HashSet<Note> getNotes(){
        return notes;
    }

    /**
     * Returns the tag in a custom link format, making it clickable and referring to the getNotes method in the TagController
     * @return - The link format for returning all notes with this tag
     */
    public String toLink(){
        return "<a href=\"https://server.nl/getAllNotes/" + id + ">#" + name + "</a>";
    }

    public void addNote(Note note){
        notes.add(note);
    }
}
