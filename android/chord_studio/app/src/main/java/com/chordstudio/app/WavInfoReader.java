package com.chordstudio.app;

import java.io.IOException;
import java.io.InputStream;

/**
 * Small streaming RIFF/WAVE metadata reader for voicebank sample validation.
 * Does not decode audio, support RF64, or load sample data into memory.
 */
public final class WavInfoReader {
    private WavInfoReader() {}

    public static final class Info {
        public final int audioFormat;
        public final int channels;
        public final long sampleRate;
        public final long byteRate;
        public final int bitsPerSample;
        public final long dataBytes;
        public final double durationMs;

        Info(int audioFormat, int channels, long sampleRate, long byteRate,
             int bitsPerSample, long dataBytes) {
            this.audioFormat = audioFormat;
            this.channels = channels;
            this.sampleRate = sampleRate;
            this.byteRate = byteRate;
            this.bitsPerSample = bitsPerSample;
            this.dataBytes = dataBytes;
            this.durationMs = dataBytes * 1000.0 / byteRate;
        }
    }

    /** Reads RIFF/WAVE fmt and data chunks. Input is consumed through the first data chunk. */
    public static Info read(InputStream input) throws IOException {
        byte[] header = new byte[12];
        readFully(input, header, 0, header.length);
        if (!ascii(header, 0, "RIFF") || !ascii(header, 8, "WAVE")) {
            throw new IOException("Not a RIFF/WAVE file");
        }

        int format = -1, channels = -1, bits = -1;
        long sampleRate = -1, byteRate = -1, dataBytes = -1;
        while (true) {
            byte[] chunk = new byte[8];
            readFully(input, chunk, 0, 8);
            String id = new String(chunk, 0, 4, "US-ASCII");
            long size = u32(chunk, 4);
            if ("fmt ".equals(id)) {
                if (size < 16) throw new IOException("WAVE fmt chunk is too short");
                byte[] fmt = new byte[16];
                readFully(input, fmt, 0, fmt.length);
                format = u16(fmt, 0);
                channels = u16(fmt, 2);
                sampleRate = u32(fmt, 4);
                byteRate = u32(fmt, 8);
                bits = u16(fmt, 14);
                skipFully(input, size - 16 + (size & 1));
            } else if ("data".equals(id)) {
                dataBytes = size;
                if (format < 0 || byteRate <= 0 || channels <= 0 || sampleRate <= 0) {
                    throw new IOException("WAVE fmt chunk missing or invalid before data");
                }
                return new Info(format, channels, sampleRate, byteRate, bits, dataBytes);
            } else {
                skipFully(input, size + (size & 1));
            }
        }
    }

    private static boolean ascii(byte[] b, int offset, String value) {
        for (int i = 0; i < value.length(); i++) if (b[offset + i] != (byte)value.charAt(i)) return false;
        return true;
    }
    private static int u16(byte[] b, int i) {
        return (b[i] & 255) | ((b[i + 1] & 255) << 8);
    }
    private static long u32(byte[] b, int i) {
        return ((long)b[i] & 255) | (((long)b[i + 1] & 255) << 8)
                | (((long)b[i + 2] & 255) << 16) | (((long)b[i + 3] & 255) << 24);
    }
    private static void readFully(InputStream in, byte[] b, int off, int len) throws IOException {
        while (len > 0) {
            int n = in.read(b, off, len);
            if (n < 0) throw new IOException("Truncated WAVE file");
            off += n; len -= n;
        }
    }
    private static void skipFully(InputStream in, long count) throws IOException {
        while (count > 0) {
            long n = in.skip(count);
            if (n <= 0) {
                if (in.read() < 0) throw new IOException("Truncated WAVE chunk");
                n = 1;
            }
            count -= n;
        }
    }
}
