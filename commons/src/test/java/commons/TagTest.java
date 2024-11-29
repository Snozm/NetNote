package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TagTest {

    @Test
    public void checkConstructor() {
        var t = new Tag("Dogs");
        assertEquals("Dogs", t.getName());
    }

    @Test
    public void equalsHashCode() {
        var t1 = new Tag("Dogs");
        var t2 = new Tag("Dogs");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void notEqualsHashCode() {
        var t1 = new Tag("Dogs");
        var t2 = new Tag("Cats");
        assertNotEquals(t1, t2);
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void hasToString() {
        var actual = new Tag("Dogs").toString();
        assertTrue(actual.contains(Tag.class.getSimpleName()));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("Dogs"));
    }
}
