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
    static final byte[] EIV = "91IdM6RTh4keicMei2GfQA==".getBytes(StandardCharsets.UTF_8);
    static final long STREAM_ID = -3907568444900622110L;

    static int cseq = 0;

    static byte[] rtsp(Socket s, String method, String uri, byte[] body) throws IOException {
        String head = method + " " + uri + " RTSP/1.0\r\nCSeq: " + (++cseq) + "\r\nActive-Remote: 777\r\n"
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
        System.out.println(method + " " + uri + " -> " + sb.toString().split("\r\n")[0] + " (" + len + " bytes)");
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

    public static void main(String[] a) throws Exception {
        int controlPort = Integer.parseInt(a[0]);
        String adb = a[1];
        byte[] stream = Files.readAllBytes(Path.of(a[2]));
        int hold = Integer.parseInt(a[3]);
        boolean music = a.length > 4 && a[4].equals("--music");

        Socket control = new Socket("127.0.0.1", controlPort);
        rtsp(control, "POST", "/fp-setup", FP1);
        rtsp(control, "POST", "/fp-setup", FP2);

        NSDictionary keys = new NSDictionary();
        keys.put("ekey", EKEY);
        keys.put("eiv", EIV);
        rtsp(control, "SETUP", "rtsp://127.0.0.1/1", BinaryPropertyListWriter.writeToArray(keys));

        if (music) { // ALAC 44.1 kHz / 16-bit / stereo, as iOS sends music
            NSDictionary audio = new NSDictionary();
            audio.put("type", 96);
            audio.put("ct", 2);
            audio.put("audioFormat", 0x40000);
            audio.put("spf", 352);
            rtsp(control, "SETUP", "rtsp://127.0.0.1/1", BinaryPropertyListWriter.writeToArray(streams(audio)));
        }

        NSDictionary v = new NSDictionary();
        v.put("type", 110);
        v.put("streamConnectionID", STREAM_ID);
        byte[] videoSetup = BinaryPropertyListWriter.writeToArray(streams(v));
        byte[] resp = rtsp(control, "SETUP", "rtsp://127.0.0.1/1", videoSetup);
        NSDictionary r = (NSDictionary) BinaryPropertyListParser.parse(resp);
        int dataPort = ((Number) ((NSDictionary) ((NSArray) r.get("streams")).objectAtIndex(0)).get("dataPort").toJavaObject()).intValue();
        int localPort = 7300;
        new ProcessBuilder(adb, "-e", "forward", "tcp:" + localPort, "tcp:" + dataPort).inheritIO().start().waitFor();
        System.out.println("video data port " + dataPort + " forwarded to " + localPort);

        // Same key derivation as the receiver: replay the handshake locally.
        FairPlaySession local = new FairPlaySession();
        local.fairPlaySetup(new ByteArrayInputStream(FP1), new ByteArrayOutputStream());
        local.fairPlaySetup(new ByteArrayInputStream(FP2), new ByteArrayOutputStream());
        local.rtspSetup(new ByteArrayInputStream(BinaryPropertyListWriter.writeToArray(keys)));
        FairPlayVideoDecryptor cipher = new FairPlayVideoDecryptor(local.getFairPlayAesKey(), new byte[0], Long.toUnsignedString(STREAM_ID));

        byte[] sps = null, pps = null;
        List<byte[]> frames = new ArrayList<>();
        for (byte[] n : nals(stream)) {
            int t = n[0] & 0x1F;
            if (t == 7) sps = n;
            else if (t == 8) pps = n;
            else if (t == 1 || t == 5) frames.add(n);
        }
        Socket data = new Socket("127.0.0.1", localPort);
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
        for (byte[] f : frames) {
            byte[] payload = ByteBuffer.allocate(4 + f.length).putInt(f.length).put(f).array();
            cipher.decrypt(payload); // CTR: the same keystream XOR encrypts
            packet(out, 0, payload);
            Thread.sleep(33);
        }
        System.out.println("sent " + frames.size() + " frames; holding " + hold + "s");
        Thread.sleep(hold * 1000L);
        rtsp(control, "TEARDOWN", "rtsp://127.0.0.1/1", videoSetup);
        data.close();
        control.close();
    }
}
