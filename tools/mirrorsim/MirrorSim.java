import com.dd.plist.BinaryPropertyListParser;
import com.dd.plist.BinaryPropertyListWriter;
import com.dd.plist.NSArray;
import com.dd.plist.NSDictionary;
import com.github.serezhka.airplay.protocol.FairPlaySession;
import com.github.serezhka.airplay.protocol.fairplay.FairPlayVideoDecryptor;

import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Test sender: performs the AirPlay mirroring handshake against Mirrora (java-airplay's FairPlay
 * test vectors, no pairing), streams an H.264 file encrypted exactly like an iOS sender, then
 * tears the stream down. Optionally starts an ALAC music stream first.
 * Usage: MirrorSim <controlPort> <adbPath> <stream.h264> <holdSeconds> [--music]
 */
public class MirrorSim {
    static byte[] s8(int... v) { byte[] b = new byte[v.length]; for (int i = 0; i < v.length; i++) b[i] = (byte) v[i]; return b; }

    static final byte[] FP1 = s8(70, 80, 76, 89, 3, 1, 1, 0, 0, 0, 0, 4, 2, 0, 0, -69);
    static final byte[] FP2 = s8(70, 80, 76, 89, 3, 1, 3, 0, 0, 0, 0, -104, 0, -113, 26, -100, -40, -92, -10, 52, 109, 20, 120, 6, -62, -67, -118, 75, -47, -71, -109, -45, -61, 106, -95, 1, 36, -104, -7, 78, -1, -13, 70, 123, -49, 27, 49, -104, 98, 92, -94, 69, -114, 62, -48, 30, -35, 53, -25, 41, 53, 125, -7, 75, -128, -51, 10, -50, 35, 84, -42, -116, -29, 127, 94, 24, -16, -49, -46, 109, 65, 103, 21, 63, -64, -76, 54, 35, 22, 111, 8, -58, 111, -45, 1, 56, 14, -80, -98, -97, -115, -24, 59, -46, -82, -57, -92, 1, -15, -5, -67, -13, 46, 10, -43, 81, -24, 121, 63, -25, -63, 25, 35, 51, -103, -91, 53, 76, -59, 67, 7, 30, -68, -50, -32, -84, -123, 34, -82, 27, -85, 51, -44, 65, -60, 120, -11, 99, -50, -3, 66, 117, -5, 85, 90, 58, -29, 58, -40, -71, -7, -108, -7, -75);
    static final byte[] EKEY = s8(70, 80, 76, 89, 1, 2, 1, 0, 0, 0, 0, 60, 0, 0, 0, 0, 63, 121, 70, -69, 3, -8, 117, -13, 83, 72, 105, -51, -11, -43, -1, 17, 0, 0, 0, 16, 24, -109, 13, 105, -32, -125, -73, -128, 21, 29, -31, 72, -41, 112, -36, -75, 57, 110, 71, -72, -25, -59, 102, 22, 19, -43, 35, 74, -20, 86, 15, 16, 126, 5, 15, -45);
    /** 16 bytes, as iOS sends (only audio uses it). */
    static final byte[] EIV = java.util.Base64.getDecoder().decode("91IdM6RTh4keicMei2GfQA==");
    static final long STREAM_ID = -3907568444900622110L;

    static int cseq = 0;
    static String remote = "777";
    static String lastStatus = "";

    static String rtspStatus(Socket s, String method, String uri, byte[] body) throws IOException {
        rtsp(s, method, uri, body);
        return lastStatus;
    }

    static byte[] rtsp(Socket s, String method, String uri, byte[] body) throws IOException {
        String head = method + " " + uri + " RTSP/1.0\r\nCSeq: " + (++cseq) + "\r\nActive-Remote: " + remote + "\r\n"
                + "Content-Type: application/octet-stream\r\nContent-Length: " + body.length + "\r\n\r\n";
        OutputStream out = s.getOutputStream();
        out.write(head.getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
        DataInputStream in = new DataInputStream(s.getInputStream());
        StringBuilder sb = new StringBuilder();
        while (!sb.toString().endsWith("\r\n\r\n")) sb.append((char) in.readUnsignedByte());
        int len = 0;
        for (String line : sb.toString().split("\r\n")) {
            if (line.toLowerCase().startsWith("content-length:")) len = Integer.parseInt(line.substring(15).trim());
        }
        lastStatus = sb.toString().split("\r\n")[0];
        if (!uri.equals("/feedback")) System.out.println(method + " " + uri + " -> " + lastStatus + " (" + len + " bytes)");
        byte[] resp = new byte[len];
        in.readFully(resp);
        return resp;
    }

    /** Splits an Annex-B stream into NAL units (without start codes). */
    static List<byte[]> nals(byte[] d) {
        List<Integer> starts = new ArrayList<>();
        for (int i = 0; i + 3 < d.length; i++) {
            if (d[i] == 0 && d[i + 1] == 0 && (d[i + 2] == 1 || (d[i + 2] == 0 && d[i + 3] == 1))) {
                int sc = d[i + 2] == 1 ? 3 : 4;
                starts.add(i);
                starts.add(i + sc);
                i += sc - 1;
            }
        }
        List<byte[]> out = new ArrayList<>();
        for (int k = 0; k < starts.size(); k += 2) {
            int from = starts.get(k + 1);
            int to = k + 2 < starts.size() ? starts.get(k + 2) : d.length;
            byte[] n = new byte[to - from];
            System.arraycopy(d, from, n, 0, n.length);
            out.add(n);
        }
        return out;
    }

    static void packet(OutputStream out, int type, byte[] payload) throws IOException {
        ByteBuffer h = ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN);
        h.putInt(payload.length);
        h.putShort((short) type);
        out.write(h.array());
        out.write(payload);
        out.flush();
    }

    static NSDictionary streams(NSDictionary stream) {
        NSDictionary d = new NSDictionary();
        NSArray a = new NSArray(1);
        a.setValue(0, stream);
        d.put("streams", a);
        return d;
    }

    /** One ALAC "uncompressed" frame: 352 stereo 16-bit samples of a sine tone. */
    static byte[] alacFrame(int firstSample) {
        BitWriter w = new BitWriter();
        w.put(1, 3);    // ID_CPE (stereo pair)
        w.put(0, 4);    // element instance
        w.put(0, 12);   // unused
        w.put(0, 1);    // no explicit frame size: full 352
        w.put(0, 2);    // no shifted bytes
        w.put(1, 1);    // uncompressed (escape) frame
        for (int i = 0; i < 352; i++) {
            int v = (int) (8000 * Math.sin(2 * Math.PI * 440 * (firstSample + i) / 44100.0));
            w.put(v & 0xFFFF, 16); // left
            w.put(v & 0xFFFF, 16); // right
        }
        w.put(7, 3);    // ID_END
        return w.bytes();
    }

    static final class BitWriter {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        int acc, n;
        void put(int value, int bits) {
            for (int b = bits - 1; b >= 0; b--) {
                acc = (acc << 1) | ((value >> b) & 1);
                if (++n == 8) { out.write(acc); acc = 0; n = 0; }
            }
        }
        byte[] bytes() { if (n > 0) { out.write(acc << (8 - n)); acc = 0; n = 0; } return out.toByteArray(); }
    }

    static String flag(String[] a, String name, String fallback) {
        for (int i = 0; i + 1 < a.length; i++) if (a[i].equals(name)) return a[i + 1];
        return fallback;
    }

    static boolean has(String[] a, String name) {
        for (String s : a) if (s.equals(name)) return true;
        return false;
    }

    /**
     * Usage: MirrorSim <controlPort> <adbPath> <stream.h264> <holdSeconds> [options]
     *   --music        stream an encrypted ALAC tone (seq numbers wrap, some lost/reordered)
     *   --no-video     music only, no mirroring
     *   --vanish       after the frames, go silent without TEARDOWN (sender left the Wi-Fi)
     *   --name N --id ID   the sender identity in the first SETUP (for "ask before connecting")
     *   --remote R     Active-Remote (session id), default 777
     */
    public static void main(String[] a) throws Exception {
        int controlPort = Integer.parseInt(a[0]);
        String adb = a[1];
        byte[] stream = Files.readAllBytes(Path.of(a[2]));
        int hold = Integer.parseInt(a[3]);
        boolean music = has(a, "--music");
        boolean video = !has(a, "--no-video");
        boolean vanish = has(a, "--vanish");
        remote = flag(a, "--remote", "777");

        Socket control = new Socket("127.0.0.1", controlPort);
        rtsp(control, "POST", "/fp-setup", FP1);
        rtsp(control, "POST", "/fp-setup", FP2);

        NSDictionary keys = new NSDictionary();
        keys.put("ekey", EKEY);
        keys.put("eiv", EIV);
        keys.put("deviceID", flag(a, "--id", "AA:BB:CC:DD:EE:01"));
        keys.put("name", flag(a, "--name", "Test iPhone"));
        keys.put("model", "iPhone15,2");
        String status = rtspStatus(control, "SETUP", "rtsp://127.0.0.1/1", BinaryPropertyListWriter.writeToArray(keys));
        if (!status.contains("200")) {
            System.out.println("RESULT refused: " + status);
            control.close();
            return;
        }

        // Same key derivation as the receiver: replay the handshake locally.
        FairPlaySession local = new FairPlaySession();
        local.fairPlaySetup(new ByteArrayInputStream(FP1), new ByteArrayOutputStream());
        local.fairPlaySetup(new ByteArrayInputStream(FP2), new ByteArrayOutputStream());
        local.rtspSetup(new ByteArrayInputStream(BinaryPropertyListWriter.writeToArray(keys)));

        Thread audioThread = null;
        int[] audioSent = {0};
        if (music) { // ALAC 44.1 kHz / 16-bit / stereo, as iOS sends music
            NSDictionary audio = new NSDictionary();
            audio.put("type", 96);
            audio.put("ct", 2);
            audio.put("audioFormat", 0x40000);
            audio.put("spf", 352);
            byte[] resp = rtsp(control, "SETUP", "rtsp://127.0.0.1/1", BinaryPropertyListWriter.writeToArray(streams(audio)));
            NSDictionary r = (NSDictionary) BinaryPropertyListParser.parse(resp);
            int audioPort = ((Number) ((NSDictionary) ((NSArray) r.get("streams")).objectAtIndex(0)).get("dataPort").toJavaObject()).intValue();
            new ProcessBuilder(adb, "emu", "redir", "del", "udp:7400").start().waitFor();
            new ProcessBuilder(adb, "emu", "redir", "add", "udp:7400:" + audioPort).inheritIO().start().waitFor();
            System.out.println("audio data port " + audioPort + " redirected from udp 7400");
            javax.crypto.Cipher aes = javax.crypto.Cipher.getInstance("AES/CBC/NoPadding");
            javax.crypto.spec.SecretKeySpec key = new javax.crypto.spec.SecretKeySpec(Arrays.copyOf(local.getFairPlayAesKey(), 16), "AES");
            int seconds = hold + (video ? 4 : 0);
            audioThread = new Thread(() -> {
                try (java.net.DatagramSocket udp = new java.net.DatagramSocket()) {
                    java.net.InetSocketAddress to = new java.net.InetSocketAddress("127.0.0.1", 7400);
                    int total = seconds * 44100 / 352;
                    int seq = 65000; // wraps after ~4 s
                    long t0 = System.nanoTime();
                    byte[] held = null;
                    for (int i = 0; i < total; i++) {
                        byte[] frame = alacFrame(i * 352);
                        aes.init(javax.crypto.Cipher.ENCRYPT_MODE, key, new javax.crypto.spec.IvParameterSpec(EIV));
                        aes.update(frame, 0, frame.length / 16 * 16, frame, 0);
                        ByteBuffer p = ByteBuffer.allocate(12 + frame.length);
                        p.put((byte) 0x80).put((byte) 0x60).putShort((short) seq).putInt(i * 352).putInt(0x12345678).put(frame);
                        byte[] packet = p.array();
                        seq = (seq + 1) & 0xFFFF;
                        if (i % 97 == 50) continue;            // lost on the network
                        if (i % 41 == 20) { held = packet; continue; } // delivered late...
                        udp.send(new java.net.DatagramPacket(packet, packet.length, to));
                        audioSent[0]++;
                        if (held != null) {                     // ...after the next one
                            udp.send(new java.net.DatagramPacket(held, held.length, to));
                            audioSent[0]++;
                            held = null;
                        }
                        long due = t0 + (long) ((i + 1) * 352 * 1e9 / 44100);
                        long wait = due - System.nanoTime();
                        if (wait > 0) Thread.sleep(wait / 1_000_000, (int) (wait % 1_000_000));
                    }
                    System.out.println("audio: " + total + " packets, " + audioSent[0] + " sent (seq wrapped, ~1% dropped, ~2% reordered)");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            audioThread.start();
        }

        byte[] videoSetup = null;
        Socket data = null;
        if (video) {
            NSDictionary v = new NSDictionary();
            v.put("type", 110);
            v.put("streamConnectionID", STREAM_ID);
            videoSetup = BinaryPropertyListWriter.writeToArray(streams(v));
            byte[] resp = rtsp(control, "SETUP", "rtsp://127.0.0.1/1", videoSetup);
            NSDictionary r = (NSDictionary) BinaryPropertyListParser.parse(resp);
            int dataPort = ((Number) ((NSDictionary) ((NSArray) r.get("streams")).objectAtIndex(0)).get("dataPort").toJavaObject()).intValue();
            int localPort = 7300;
            new ProcessBuilder(adb, "forward", "tcp:" + localPort, "tcp:" + dataPort).inheritIO().start().waitFor();
            System.out.println("video data port " + dataPort + " forwarded to " + localPort);

            FairPlayVideoDecryptor cipher = new FairPlayVideoDecryptor(local.getFairPlayAesKey(), new byte[0], Long.toUnsignedString(STREAM_ID));
            byte[] sps = null, pps = null;
            List<byte[]> frames = new ArrayList<>();
            for (byte[] n : nals(stream)) {
                int t = n[0] & 0x1F;
                if (t == 7) sps = n;
                else if (t == 8) pps = n;
                else if (t == 1 || t == 5) frames.add(n);
            }
            data = new Socket("127.0.0.1", localPort);
            OutputStream out = data.getOutputStream();

            // Type 1: avcC-style codec config (unencrypted).
            ByteArrayOutputStream cfg = new ByteArrayOutputStream();
            cfg.write(new byte[]{1, sps[1], sps[2], sps[3], (byte) 0xFF, (byte) 0xE1});
            cfg.write(sps.length >> 8); cfg.write(sps.length);
            cfg.write(sps);
            cfg.write(1);
            cfg.write(pps.length >> 8); cfg.write(pps.length);
            cfg.write(pps);
            packet(out, 1, cfg.toByteArray());

            // Type 0: length-prefixed NAL units, AES-CTR encrypted.
            long lastBeat = System.currentTimeMillis();
            for (byte[] f : frames) {
                byte[] payload = ByteBuffer.allocate(4 + f.length).putInt(f.length).put(f).array();
                cipher.decrypt(payload); // CTR: the same keystream XOR encrypts
                packet(out, 0, payload);
                Thread.sleep(33);
                if (System.currentTimeMillis() - lastBeat > 2000) {
                    rtsp(control, "POST", "/feedback", new byte[0]);
                    lastBeat = System.currentTimeMillis();
                }
            }
            System.out.println("sent " + frames.size() + " frames");
        }

        if (vanish) {
            System.out.println("vanishing: no data, no heartbeat, sockets left open for " + hold + "s");
            Thread.sleep(hold * 1000L);
            System.out.println("RESULT vanished");
            return; // sockets die with the JVM, like a phone that never comes back
        }
        System.out.println("holding " + hold + "s with /feedback heartbeats (static screen)");
        long end = System.currentTimeMillis() + hold * 1000L;
        while (System.currentTimeMillis() < end) {
            Thread.sleep(2000);
            rtsp(control, "POST", "/feedback", new byte[0]);
        }
        if (audioThread != null) audioThread.join();
        if (video) rtsp(control, "TEARDOWN", "rtsp://127.0.0.1/1", videoSetup);
        rtsp(control, "TEARDOWN", "rtsp://127.0.0.1/1", new byte[0]);
        if (data != null) data.close();
        control.close();
        System.out.println("RESULT ok");
    }
}
