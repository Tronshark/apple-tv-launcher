package com.tronshark.btconnect;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LinkTest {
    @Test public void unknownClassIsShown() {
        assertTrue(Link.isAudio(null));
    }
}
