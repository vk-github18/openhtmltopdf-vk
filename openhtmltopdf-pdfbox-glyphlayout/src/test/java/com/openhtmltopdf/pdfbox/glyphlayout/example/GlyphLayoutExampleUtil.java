package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutFontLoaderAwt;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.FontFormatException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Utility methods for examples
 */
public class GlyphLayoutExampleUtil {

    public static final String OUTPUT_DIR_NAME = "openhtmltopdf-pdfbox-glyphlayout/target/glyphlayout-example";


    /**
     * Load a font
     * @param doc document
     * @param path path for font file
     * @return loaded font
     * @throws IOException if an I/O error occurs
     */
    public static PDType0Font loadPDType0Font(PDDocument doc, String path) throws IOException {
        try (InputStream inputStream = GlyphLayoutExampleUtil.class.getResourceAsStream(path)) {
            Objects.requireNonNull(inputStream, "Font not found: " + path);
            return PDType0Font.load(doc, inputStream, true);
        }
    }

    /**
     * Load the contents of an HTML file as string
     * @param exampleHtmlPath path of file
     * @return contents as string
     * @throws IOException if an I/O error occurs
     */
    public static String loadHtml(String exampleHtmlPath) throws IOException {
        // Load example HTML from resources
        try (InputStream is = GlyphLayoutExampleBidi.class.getResourceAsStream(exampleHtmlPath)) {
            Objects.requireNonNull(is, "Could not find Html resource " + exampleHtmlPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            return br.lines().collect(Collectors.joining("\n"));
        }
    }
}
