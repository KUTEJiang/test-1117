package com.example.photos.util;

import org.apache.tika.Tika;
import org.apache.tika.mime.MimeTypes;

import java.io.IOException;
import java.io.InputStream;

public class MimeUtils {
    private static final Tika TIKA = new Tika();

    public static String detect(InputStream in) throws IOException {
        return TIKA.detect(in);
    }

    public static boolean isImage(String mime) {
        return mime != null && mime.startsWith("image/");
    }
}
