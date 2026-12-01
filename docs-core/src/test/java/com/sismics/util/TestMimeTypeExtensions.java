package com.sismics.util;

import com.sismics.util.mime.MimeTypeUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.assertEquals;

/** Verifies the public extension contract used for attachment downloads. */
@RunWith(Parameterized.class)
public class TestMimeTypeExtensions {
    @Parameterized.Parameters(name = "{0} -> {1}")
    public static Collection<Object[]> cases() {
        return Arrays.asList(new Object[][] {
            {"application/zip", "zip"}, {"image/gif", "gif"},
            {"image/jpeg", "jpg"}, {"image/png", "png"},
            {"application/pdf", "pdf"},
            {"application/vnd.oasis.opendocument.text", "odt"},
            {"application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx"},
            {"text/plain", "txt"}, {"text/csv", "csv"},
            {"video/mp4", "mp4"}, {"video/webm", "webm"},
            {"application/x-unknown-course-format", "bin"}
        });
    }
    private final String mimeType;
    private final String extension;
    public TestMimeTypeExtensions(String mimeType, String extension) {
        this.mimeType = mimeType;
        this.extension = extension;
    }
    @Test public void returnsSafeDownloadExtension() {
        assertEquals(extension, MimeTypeUtil.getFileExtension(mimeType));
    }
}
