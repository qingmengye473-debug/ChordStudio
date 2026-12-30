package com.chordstudio.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Conservative parser for classic UTAU oto.ini entries.
 * Values are kept in milliseconds; WAV decoding and resampler behavior are out of scope.
 */
public final class OtoIniParser {
    private OtoIniParser() {}

    public static final class Entry {
        public final String wav;
        public final String alias;
        public final double offset;
        public final double consonant;
        public final double cutoff;
        public final double preutterance;
        public final double overlap;
        public final int lineNumber;

        Entry(String wav, String alias, double offset, double consonant,
              double cutoff, double preutterance, double overlap, int lineNumber) {
            this.wav = wav; this.alias = alias; this.offset = offset;
            this.consonant = consonant; this.cutoff = cutoff;
            this.preutterance = preutterance; this.overlap = overlap;
            this.lineNumber = lineNumber;
        }

        /** Negative cutoff is relative to the end of the source WAV, positive to its start. */
        public double sampleEndMs(double wavDurationMs) {
            return cutoff < 0 ? wavDurationMs + cutoff : cutoff;
        }

        public double sampleStartMs() { return offset; }

        public List<String> validate(double wavDurationMs) {
            List<String> warnings = new ArrayList<>();
            if (wav == null || wav.trim().isEmpty()) warnings.add("missing WAV filename");
            if (alias == null || alias.trim().isEmpty()) warnings.add("missing phoneme alias");
            if (!Double.isFinite(wavDurationMs) || wavDurationMs <= 0) {
                warnings.add("invalid WAV duration");
                return Collections.unmodifiableList(warnings);
            }
            if (offset < 0) warnings.add("negative offset");
            if (consonant < 0) warnings.add("negative consonant/fixed region");
            if (preutterance < 0) warnings.add("negative preutterance");
            if (overlap < 0) warnings.add("negative overlap");
            double end = sampleEndMs(wavDurationMs);
            if (end <= offset) warnings.add("cutoff/end is not after offset");
            if (end < 0) warnings.add("sample end is negative");
            if (end > wavDurationMs) warnings.add("sample end exceeds WAV duration");
            if (offset + consonant > end)
                warnings.add("fixed/consonant region extends beyond sample end");
            if (preutterance > consonant) warnings.add("preutterance exceeds fixed/consonant region");
            if (overlap > preutterance) warnings.add("overlap exceeds preutterance");
            return Collections.unmodifiableList(warnings);
        }
    }

    public static final class ParseResult {
        public final List<Entry> entries;
        public final List<String> errors;
        ParseResult(List<Entry> entries, List<String> errors) {
            this.entries = Collections.unmodifiableList(entries);
            this.errors = Collections.unmodifiableList(errors);
        }
    }

    /** Parses lines of the form file.wav=alias,offset,consonant,cutoff,preutterance,overlap. */
    public static ParseResult parse(Reader source) throws IOException {
        BufferedReader reader = source instanceof BufferedReader
                ? (BufferedReader) source : new BufferedReader(source);
        List<Entry> entries = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith(";") || trimmed.startsWith("#")) continue;
            int equals = line.indexOf('=');
            if (equals <= 0) {
                errors.add("Line " + lineNumber + ": missing filename=alias,parameters");
                continue;
            }
            String wav = line.substring(0, equals).trim();
            String rhs = line.substring(equals + 1).trim();
            String[] fields = rhs.split(",", -1);
            if (fields.length != 6) {
                errors.add("Line " + lineNumber + ": expected alias plus 5 numeric parameters");
                continue;
            }
            try {
                String alias = fields[0].trim();
                double offset = number(fields[1]);
                double consonant = number(fields[2]);
                double cutoff = number(fields[3]);
                double preutterance = number(fields[4]);
                double overlap = number(fields[5]);
                entries.add(new Entry(wav, alias, offset, consonant, cutoff,
                        preutterance, overlap, lineNumber));
            } catch (NumberFormatException ex) {
                errors.add("Line " + lineNumber + ": invalid numeric parameter");
            }
        }
        return new ParseResult(entries, errors);
    }

    private static double number(String value) {
        double parsed = Double.parseDouble(value.trim());
        if (Double.isNaN(parsed) || Double.isInfinite(parsed))
            throw new NumberFormatException(String.format(Locale.ROOT, "not finite: %s", value));
        return parsed;
    }
}
