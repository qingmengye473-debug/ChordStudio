package com.chordstudio.app;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.Assert.*;

public class WavInfoReaderTest {
    private static void le16(ByteArrayOutputStream out, int n) {
        out.write(n & 255); out.write((n >>> 8) & 255);
    }
    private static void le32(ByteArrayOutputStream out, long n) {
        out.write((int)n & 255); out.write((int)(n >>> 8) & 255);
        out.write((int)(n >>> 16) & 255); out.write((int)(n >>> 24) & 255);
    }
    private static void tag(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes("US-ASCII"));
    }
    private static byte[] wav(int sampleRate, int channels, int bits, int dataBytes) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        tag(body, "WAVE"); tag(body, "fmt "); le32(body, 16);
        le16(body, 1); le16(body, channels); le32(body, sampleRate);
        le32(body, sampleRate * channels * bits / 8);
        le16(body, channels * bits / 8); le16(body, bits);
        tag(body, "data"); le32(body, dataBytes);
        for (int i = 0; i < dataBytes; i++) body.write(0);
        ByteArrayOutputStream file = new ByteArrayOutputStream();
        tag(file, "RIFF"); le32(file, body.size()); file.write(body.toByteArray());
        return file.toByteArray();
    }

    @Test public void readsPcmDurationAndFormat() throws Exception {
        WavInfoReader.Info info = WavInfoReader.read(new ByteArrayInputStream(wav(44100, 2, 16, 176400)));
        assertEquals(1, info.audioFormat);
        assertEquals(2, info.channels);
        assertEquals(44100, info.sampleRate);
        assertEquals(176400, info.byteRate);
        assertEquals(16, info.bitsPerSample);
        assertEquals(1000, info.durationMs, 0.001);
    }

    @Test public void rejectsNonWaveAndTruncatedFiles() throws Exception {
        try {
            WavInfoReader.read(new ByteArrayInputStream(new byte[12]));
            fail("expected invalid header");
        } catch (IOException expected) { }
        try {
            WavInfoReader.read(new ByteArrayInputStream(new byte[] {'R','I','F','F'}));
            fail("expected truncated header");
        } catch (IOException expected) { }
    }
}
