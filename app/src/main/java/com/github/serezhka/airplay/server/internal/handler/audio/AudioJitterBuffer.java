package com.github.serezhka.airplay.server.internal.handler.audio;

/**
 * Puts RTP audio packets back in order before they are decoded.
 *
 * <p>AirPlay audio arrives over UDP, so packets can be lost, duplicated or reordered, and the
 * 16-bit sequence number wraps every few minutes (about 9 minutes for music, 12 for mirroring
 * audio). Packets are released in sequence order. A missing packet is waited for while up to
 * {@link #MAX_HELD} later packets pile up; after that it is given up on and reported as lost, so
 * the renderer can fill the gap with silence instead of the stream stalling.
 *
 * <p>Not thread-safe: one instance per UDP channel, used from its event loop.
 */
public final class AudioJitterBuffer {

    public interface Sink {
        /** The next packet in order. */
        void onPacket(Object packet);

        /** {@code count} packets were never received, between the last packet and the next. */
        void onLost(int count);
    }

    /** Packets held back waiting for a gap to fill: ~60 ms of ALAC, ~90 ms of AAC-ELD. */
    static final int MAX_HELD = 8;
    /** A jump larger than this (either way) means the sender restarted the stream. */
    static final int CAPACITY = 256;

    private final Object[] slots = new Object[CAPACITY];
    private final Sink sink;
    private long next = -1; // extended sequence number expected next
    private int held;

    public AudioJitterBuffer(Sink sink) {
        this.sink = sink;
    }

    public void push(int seq16, Object packet) {
        if (next < 0) {
            next = seq16 & 0xFFFF;
        }
        long seq = extend(seq16);
        long ahead = seq - next;
        if (ahead < 0) {
            if (ahead < -CAPACITY) {
                restart(seq);
            } else {
                return; // late or duplicate: already played or given up on
            }
        } else if (ahead >= CAPACITY) {
            restart(seq);
        }

        int slot = slot(seq);
        if (slots[slot] != null) {
            return; // duplicate of a packet still waiting
        }
        slots[slot] = packet;
        held++;
        drain();

        if (held >= MAX_HELD) {
            int lost = 0;
            while (slots[slot(next)] == null) {
                next++;
                lost++;
            }
            sink.onLost(lost);
            drain();
        }
    }

    /** Packets waiting for a missing one, for tests. */
    int held() {
        return held;
    }

    private void drain() {
        int slot;
        while (slots[slot = slot(next)] != null) {
            Object packet = slots[slot];
            slots[slot] = null;
            held--;
            next++;
            sink.onPacket(packet);
        }
    }

    private void restart(long seq) {
        java.util.Arrays.fill(slots, null);
        held = 0;
        next = seq;
    }

    /** The extended sequence number nearest {@link #next} with these low 16 bits. */
    private long extend(int seq16) {
        int diff = (short) ((seq16 & 0xFFFF) - (int) (next & 0xFFFF));
        return next + diff;
    }

    private static int slot(long seq) {
        return (int) (seq & (CAPACITY - 1));
    }
}
