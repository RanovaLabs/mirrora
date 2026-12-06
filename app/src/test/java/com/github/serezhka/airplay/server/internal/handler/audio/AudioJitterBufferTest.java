package com.github.serezhka.airplay.server.internal.handler.audio;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AudioJitterBufferTest {

    /** Played packets in order; a lost run of n appears as "-n". */
    private final List<String> out = new ArrayList<>();
    private AudioJitterBuffer buffer;

    @Before
    public void setUp() {
        buffer = new AudioJitterBuffer(new AudioJitterBuffer.Sink() {
            @Override
            public void onPacket(Object packet) {
                out.add(String.valueOf(packet));
            }

            @Override
            public void onLost(int count) {
                out.add("-" + count);
            }
        });
    }

    private void push(int... seqs) {
        for (int s : seqs) {
            buffer.push(s & 0xFFFF, s & 0xFFFF);
        }
    }

    @Test
    public void inOrderPlaysImmediately() {
        push(100, 101, 102);
        assertEquals(Arrays.asList("100", "101", "102"), out);
        assertEquals(0, buffer.held());
    }

    @Test
    public void reorderedPacketsArePutBackInOrder() {
        push(10, 12, 11, 13);
        assertEquals(Arrays.asList("10", "11", "12", "13"), out);
    }

    @Test
    public void wrapsAroundSixteenBits() {
        // The old handler dropped everything after 65535 -> 0: audio went silent for good.
        push(65533, 65534, 65535, 0, 1, 2);
        assertEquals(Arrays.asList("65533", "65534", "65535", "0", "1", "2"), out);
    }

    @Test
    public void reorderAcrossTheWrap() {
        push(65534, 0, 65535, 1);
        assertEquals(Arrays.asList("65534", "65535", "0", "1"), out);
    }

    @Test
    public void lostPacketIsSkippedAfterABriefWait() {
        push(1);
        // 2 never arrives; 3.. pile up until MAX_HELD, then 2 is given up on.
        for (int s = 3; s < 3 + AudioJitterBuffer.MAX_HELD; s++) {
            push(s);
        }
        List<String> expected = new ArrayList<>(Arrays.asList("1", "-1"));
        for (int s = 3; s < 3 + AudioJitterBuffer.MAX_HELD; s++) {
            expected.add(String.valueOf(s));
        }
        assertEquals(expected, out);
        assertEquals(0, buffer.held());
        push(3 + AudioJitterBuffer.MAX_HELD);
        assertEquals(String.valueOf(3 + AudioJitterBuffer.MAX_HELD), out.get(out.size() - 1));
    }

    @Test
    public void lateArrivalAfterGivingUpIsIgnored() {
        push(1);
        for (int s = 3; s < 3 + AudioJitterBuffer.MAX_HELD; s++) {
            push(s);
        }
        int before = out.size();
        push(2); // too late: its slot was already filled with silence
        assertEquals(before, out.size());
    }

    @Test
    public void duplicatesArePlayedOnce() {
        push(5, 5, 6, 6, 8, 8, 7);
        assertEquals(Arrays.asList("5", "6", "7", "8"), out);
    }

    @Test
    public void bigJumpRestartsTheStream() {
        push(100, 101, 40000, 40001);
        assertEquals(Arrays.asList("100", "101", "40000", "40001"), out);
    }

    @Test
    public void lossOfSeveralInARowIsReportedOnce() {
        push(1);
        int resume = 5; // 2, 3, 4 lost
        for (int s = resume; s < resume + AudioJitterBuffer.MAX_HELD; s++) {
            push(s);
        }
        assertEquals("-3", out.get(1));
        assertEquals(String.valueOf(resume), out.get(2));
    }

    @Test
    public void longRunPlaysEveryPacketThroughSeveralWraps() {
        int start = 61000;
        int n = 200_000; // ~3 wraps
        push(start); // the stream starts at whichever packet arrives first
        for (int i = 1; i < n - 1; i += 2) { // then pairs swapped: constant reordering
            push(start + i + 1, start + i);
        }
        push(start + n - 1);
        assertEquals(n, out.size());
        for (int i = 0; i < n; i++) {
            assertEquals(String.valueOf((start + i) & 0xFFFF), out.get(i));
        }
    }
}
