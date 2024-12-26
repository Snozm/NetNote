package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class File {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;
    private String url;
    private String type;

    protected File() {

    }

    /**
     * Constructor for File.
     * @param name File name.
     * @param url File URL.
     * @param type File type.
     */
    public File(String name, String url, String type) {
        this.name = name;
        this.url = url;
        this.type = type;
    }

    /**
     * Getter for file id.
     * @return Existing file id.
     */
    public long getId() {
        return id;
    }

    /**
     * Setter for file id.
     * @param id New file id.
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Getter for file name.
     * @return Existing file name.
     */
    public String getName() {
        return name;
    }

    /**
     * Setter for file name.
     * @param name New file name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Getter for file url.
     * @return Existing file url.
     */
    public String getUrl() {
        return url;
    }

    /**
     * Setter for file url.
     * @param url New file url.
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Getter for file type.
     * @return Existing file type.
     */
    public String getType() {
        return type;
    }

    /**
     * Setter for file type.
     * @param type New file type.
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Equals method for file.
     * @param obj Object to compare file to.
     * @return Boolean.
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * Hashcode method for file.
     * @return Hashcode.
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * To String method for file.
     * @return File in String format.
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
