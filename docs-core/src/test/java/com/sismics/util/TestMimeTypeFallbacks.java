package com.sismics.util;

import com.sismics.util.mime.MimeTypeUtil;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.nio.file.Path;
import static org.junit.Assert.assertEquals;

/** Covers unknown types and Windows CSV registry compatibility. */
public class TestMimeTypeFallbacks {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    @Test public void unknownContentAndMissingNameUseBinaryFallback() throws Exception {
        Path file = temporary.newFile("sample.no-course-mime").toPath();
        assertEquals("application/octet-stream", MimeTypeUtil.guessMimeType(file, null));
    }
    @Test public void missingPlatformTypeFallsBackToProvidedFileName() throws Exception {
        Path file = temporary.newFile("sample.no-course-mime").toPath();
        assertEquals("text/plain", MimeTypeUtil.guessMimeType(file, "notes.txt"));
    }
    @Test public void csvUsesConsistentMimeAcrossOperatingSystems() throws Exception {
        Path file = temporary.newFile("notes.csv").toPath();
        assertEquals("text/csv", MimeTypeUtil.guessMimeType(file, "notes.csv"));
    }
    @Test public void upperCaseCsvUsesConsistentMime() throws Exception {
        Path file = temporary.newFile("NOTES.CSV").toPath();
        assertEquals("text/csv", MimeTypeUtil.guessMimeType(file, "NOTES.CSV"));
    }
    @Test public void zipUsesCanonicalMimeOnWindowsAndLinux() throws Exception {
        Path file = temporary.newFile("course.zip").toPath();
        assertEquals("application/zip", MimeTypeUtil.guessMimeType(file, "course.zip"));
    }
}
