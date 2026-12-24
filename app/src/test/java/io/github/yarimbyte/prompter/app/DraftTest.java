package io.github.yarimbyte.prompter.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.yarimbyte.prompter.app.Draft.Return;
import io.github.yarimbyte.prompter.app.Texts.Text;
import org.junit.Test;

public class DraftTest {

    private static final Text OLD = new Text("a", "Tanıtım", "Eski söz");
    private static final Text NEWER = new Text("a", "Tanıtım", "Yeni söz");

    @Test
    public void anUntouchedEditorHasNothingToWriteOverANewerText() {
        Draft stale = new Draft(OLD);
        assertFalse(stale.changed("Tanıtım", "Eski söz"));
        assertEquals(Return.RELOAD, stale.returned(NEWER, "Tanıtım", "Eski söz"));
    }

    @Test
    public void anUntouchedEditorOfADeletedTextClosesInsteadOfBringingItBack() {
        assertEquals(Return.CLOSE, new Draft(OLD).returned(null, "Tanıtım", "Eski söz"));
    }

    @Test
    public void wordsTypedHereStayOnTheScreen() {
        assertEquals(Return.STAY, new Draft(OLD).returned(NEWER, "Tanıtım", "Eski söz ve biraz daha"));
        assertEquals(Return.STAY, new Draft(OLD).returned(null, "Tanıtım", "Eski söz ve biraz daha"));
    }

    @Test
    public void aNewTextIsNotTakenForADeletedOne() {
        assertEquals(Return.STAY, new Draft(new Text("c", "", "")).returned(null, "", ""));
        assertTrue(new Draft(new Text("c", "", "")).changed("Paylaşılan", "Merhaba"));
    }

    @Test
    public void afterWritingTheSameWordsAreNotWrittenAgain() {
        Draft draft = new Draft(OLD);
        draft.kept(NEWER);
        assertFalse(draft.changed("Tanıtım", "Yeni söz"));
        assertEquals(Return.STAY, draft.returned(NEWER, "Tanıtım", "Yeni söz"));
    }
}
