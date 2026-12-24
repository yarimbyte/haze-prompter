package io.github.yarimbyte.prompter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TakeTest {

    @Test
    public void theScriptFollowsTheCamerasRecording() {
        Take take = new Take(false);
        assertEquals(Take.Change.STARTED, take.now(true));
        assertEquals(Take.Change.ENDED, take.now(false));
        assertEquals(Take.Change.STARTED, take.now(true));
    }

    @Test
    public void aRepeatedNoticeChangesNothingSoAScriptStoppedByHandStaysStopped() {
        Take take = new Take(false);
        assertEquals(Take.Change.NONE, take.now(false));
        take.now(true);
        assertEquals(Take.Change.NONE, take.now(true));
    }

    @Test
    public void aWindowOpenedDuringARecordingDoesNotStartByItself() {
        Take take = new Take(true);
        assertEquals(Take.Change.NONE, take.now(true));
        assertEquals(Take.Change.ENDED, take.now(false));
    }
}
