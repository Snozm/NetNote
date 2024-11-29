package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileTest {

    @Test
    public void checkConstructor() {
        var f = new File("Image", "https://test.org", "jpg");
        assertEquals("Image", f.getName());
        assertEquals("https://test.org", f.getUrl());
        assertEquals("jpg", f.getType());
    }

    @Test
    public void equalsHashCode() {
        var f1 = new File("Image", "https://test.org", "jpg");
        var f2 = new File("Image", "https://test.org", "jpg");
        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
    }

    @Test
    public void notEqualsHashCode() {
        var f1 = new File("Image", "https://test.org", "jpg");
        var f2 = new File("Image", "https://test.org", "png");
        assertNotEquals(f1, f2);
        assertNotEquals(f1.hashCode(), f2.hashCode());
    }

    @Test
    public void hasToString() {
        var actual = new File("Image", "https://test.org", "jpg").toString();
        assertTrue(actual.contains(File.class.getSimpleName()));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("Image"));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("https://test.org"));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("jpg"));

    }
}
