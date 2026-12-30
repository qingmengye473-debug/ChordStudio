package com.chordstudio.app;

import org.junit.Test;
import java.io.StringReader;
import static org.junit.Assert.*;

public class OtoIniParserTest {
    @Test public void parsesClassicEntryAndNegativeCutoff() throws Exception {
        OtoIniParser.ParseResult r = OtoIniParser.parse(new StringReader(
                "; comment\na.wav=あ,10,80,-25,55,20\n"));
        assertTrue(r.errors.toString(), r.errors.isEmpty());
        assertEquals(1, r.entries.size());
        OtoIniParser.Entry e = r.entries.get(0);
        assertEquals("あ", e.alias);
        assertEquals(10, e.offset, 0.001);
        assertEquals(975, e.sampleEndMs(1000), 0.001);
    }

    @Test public void reportsMalformedAndNonFiniteValues() throws Exception {
        OtoIniParser.ParseResult r = OtoIniParser.parse(new StringReader(
                "badline\nb.wav=x,0,1,2,3\nc.wav=x,NaN,1,2,3,4\n"));
        assertEquals(3, r.errors.size());
        assertEquals(0, r.entries.size());
    }

    @Test public void keepsMultipleEntriesAndLineNumbers() throws Exception {
        OtoIniParser.ParseResult r = OtoIniParser.parse(new StringReader(
                "\n;skip\na.wav=a,0,20,0,10,5\nb.wav=b,1,30,-10,15,6\n"));
        assertEquals(2, r.entries.size());
        assertEquals(3, r.entries.get(0).lineNumber);
        assertEquals(4, r.entries.get(1).lineNumber);
    }

    @Test public void warnsWhenTimingDoesNotFitSample() throws Exception {
        OtoIniParser.Entry e = OtoIniParser.parse(new StringReader(
                "a.wav=a,98,50,-5,60,70\n")).entries.get(0);
        assertTrue(e.validate(100).contains("cutoff/end is not after offset"));
    }
    @Test public void warnsOnInvalidDurationAndFixedRegionPastEnd() throws Exception {
        OtoIniParser.Entry e = OtoIniParser.parse(new StringReader(
                "a.wav=a,0,90,-10,20,5\\n")).entries.get(0);
        assertTrue(e.validate(Double.NaN).contains("invalid WAV duration"));
        assertTrue(e.validate(100).contains(
                "fixed/consonant region extends beyond sample end"));
    }

    @Test public void warnsOnMissingAlias() throws Exception {
        OtoIniParser.Entry e = OtoIniParser.parse(new StringReader(
                "a.wav=,0,10,0,5,1\\n")).entries.get(0);
        assertTrue(e.validate(100).contains("missing phoneme alias"));
    }

}
