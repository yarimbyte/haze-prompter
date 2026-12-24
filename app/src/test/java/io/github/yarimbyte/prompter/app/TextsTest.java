package io.github.yarimbyte.prompter.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import io.github.yarimbyte.prompter.app.Texts.Text;
import org.json.JSONException;
import org.junit.Test;

public class TextsTest {

    private static Texts two() {
        Texts texts = new Texts();
        texts.put(new Text("a", "Tanıtım", "Merhaba \"dünya\"\nikinci satır"));
        texts.put(new Text("b", "", "\n  Bugün ne yaptık?  \nsonrası"));
        return texts;
    }

    @Test
    public void whatIsKeptComesBackAsItWas() throws JSONException {
        Texts back = Texts.parse(two().json());
        assertEquals(2, back.all().size());
        assertEquals("Merhaba \"dünya\"\nikinci satır", back.find("a").body);
        assertEquals("Tanıtım", back.find("a").title);
        assertEquals("b", back.all().get(0).id);
    }

    @Test
    public void aTextWithoutATitleIsNamedByItsFirstLine() {
        assertEquals("Bugün ne yaptık?", two().find("b").name());
        assertEquals("Tanıtım", two().find("a").name());
    }

    @Test
    public void aChangedTextGoesOnTopOnceAndAnUnchangedOneStays() {
        Texts texts = two();
        assertFalse(texts.put(new Text("a", "Tanıtım", "Merhaba \"dünya\"\nikinci satır")));
        assertEquals("b", texts.all().get(0).id);
        assertTrue(texts.put(new Text("a", "Tanıtım", "Yeni söz")));
        assertEquals("a", texts.all().get(0).id);
        assertEquals(2, texts.all().size());
        assertEquals("Yeni söz", texts.find("a").body);
    }

    @Test
    public void clearingATextKeepsWhatItSaid() {
        Texts texts = two();
        assertFalse(texts.put(new Text("a", "Tanıtım", " \n ")));
        assertFalse(texts.put(new Text("c", "Boş", "")));
        assertEquals("Merhaba \"dünya\"\nikinci satır", texts.find("a").body);
        assertNull(texts.find("c"));
    }

    @Test
    public void aRemovedTextIsGoneAndAnUnknownOneIsNotAnError() {
        Texts texts = two();
        texts.remove("a");
        texts.remove("zzz");
        assertNull(texts.find("a"));
        assertEquals(1, texts.all().size());
    }

    @Test
    public void aBrokenFileIsAnErrorAndNotAnEmptyList() {
        assertThrows(JSONException.class, () -> Texts.parse("{\"texts\":["));
        assertThrows(JSONException.class, () -> Texts.parse("{}"));
    }
}
