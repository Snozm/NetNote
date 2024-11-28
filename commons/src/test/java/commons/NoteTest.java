package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class NoteTest {

    Note n1;
    Note n2;
    Note n3;
    List<NoteCollection> collections = new ArrayList<>();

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
    }

    @Test
    public void getIdTest() {
        assertEquals(0, n1.getId());
    }

    @Test
    public void getTitleTest() {
        assertEquals("Chicken Curry Recipe", n1.getTitle());
    }

    @Test
    public void getTextTest() {
        assertEquals("Saute a diced onion in olive oil until lightly " +
                "browned. Stir in the seasonings (garlic, curry powder, cinnamon, paprika, bay leaf, ginger, " +
                "sugar and salt). Add the chicken pieces, tomato paste, yogurt, and coconut milk. Bring to a boil, " +
                "reduce the heat, and simmer for 20 to 25 minutes. Remove the bay leaf and stir in the lemon juice " +
                "and cayenne pepper. Continue simmering for about 5 more minutes.", n1.getText());
    }

    @Test
    public void getCollectionsTest() {
        assertEquals(collections, n1.getCollections());
    }

    @Test
    public void equalsTest() {
        assertEquals(n1, n2);
    }

    @Test
    public void notEqualsTest() {
        System.out.println(n1.getId());
        System.out.println(n3.getId());
        assertNotEquals(n1, n3);
    }

    @Test
    public void equalsHashCodeTest() {
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void notEqualsHashCodeTest() {
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void equalsToStringTest() {
        assertEquals(n1.toString(), n2.toString());
    }

    @Test
    public void notEqualsToStringTest() {
        assertNotEquals(n1.toString(), n3.toString());
    }

}
