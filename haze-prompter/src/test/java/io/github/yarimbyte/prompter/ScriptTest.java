package io.github.yarimbyte.prompter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ScriptTest {

    @Test
    public void theTextStaysAsWrittenAndOnlySpokenWordsAreCounted() {
        Script script = new Script("Merhaba,\n- bugün 3 iş var -");
        assertEquals("Merhaba,\n- bugün 3 iş var -", script.text());
        assertEquals(5, script.words());
        assertEquals(0, new Script("- •").words());
    }
}
