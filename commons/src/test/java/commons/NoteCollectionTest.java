package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NoteCollectionTest {

    Note n1;
    Note n2;
    Note n3;
    List<NoteCollection> collections = new ArrayList<>();

    List<Note> notes = new ArrayList<>();
    NoteCollection c1;
    NoteCollection c2;
    NoteCollection c3;
    NoteCollection c4;

    @BeforeEach
    public void setUp() {
        n1 = new Note("Chicken Curry Recipe", "Saute a diced onion in olive oil until lightly " +
                "browned. Stir in the seasonings (garlic, curry powder, cinnamon, paprika, bay leaf, ginger, " +
                "sugar and salt). Add the chicken pieces, tomato paste, yogurt, and coconut milk. Bring to a boil, " +
                "reduce the heat, and simmer for 20 to 25 minutes. Remove the bay leaf and stir in the lemon juice " +
                "and cayenne pepper. Continue simmering for about 5 more minutes.",
                null, null, collections);
        n2 = n1;
        n3 = new Note("Chicken Curry Recipe", "Saute a diced onion in olive oil until lightly" +
                "browned. Stir in the seasonings (garlic, curry powder, cinnamon, paprika, bay leaf, ginger, " +
                "sugar and salt). Add the chicken pieces, tomato paste, yogurt, and coconut milk. Bring to a boil, " +
                "reduce the heat, and simmer for 20 to 25 minutes. Remove the bay leaf and stir in the lemon juice " +
                "and cayenne pepper. Continue simmering for about 5 more minutes.",
                null, null, collections);
        notes.add(n1);
        notes.add(n2);
        notes.add(n3);
        c1 = new NoteCollection("Recipes", false, notes);
        c2 = c1;
        c3 = new NoteCollection("recipes", false, notes);
    }

    @Test
    public void getIdTest() {
        assertEquals(0, c1.getId());
    }

    @Test
    public void getTitleTest() {
        assertEquals("Recipes", c1.getTitle());
    }

    @Test
    public void isDefaultTest() {
        assertFalse(c1.isDefault());
    }

    @Test
    public void getNotesTest() {
        assertEquals(notes, c1.getNotes());
    }

    @Test
    public void equalsTest() {
        assertEquals(c1, c2);
    }

    @Test
    public void notEqualsTest() {
        assertNotEquals(c1, c3);
    }

    @Test
    public void equalsHashCodeTest() {
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    public void notEqualsHashCodeTest() {
        assertNotEquals(c1.hashCode(), c3.hashCode());
    }

    @Test
    public void equalsToStringTest() {
        assertEquals(c1.toString(), c2.toString());
    }

    @Test
    public void notEqualsToStringTest() {
        assertNotEquals(c1.toString(), c3.toString());
    }
}