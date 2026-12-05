package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.awt.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.FontFormatException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Example for PdfBoxGlyphLayoutProcessorAwt for correct glyph layout
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutExampleDin91379 {
    public static final String OUTPUT_DIR_NAME = "openhtmltopdf-pdfbox-glyphlayout-awt/target/glyphlayout-example";

    public static void main(String[] args) throws Exception {
        new PdfBoxGlyphLayoutExampleDin91379().run("/html/GlyphLayoutExampleDin91379.html", true);
        new PdfBoxGlyphLayoutExampleDin91379().run("/html/NoGlyphLayoutExampleDin91379.html", false);
    }

    public void run(String exampleHtmlPath, boolean useGlyphLayoutProcessor) throws IOException, FontFormatException {
        String baseName = exampleHtmlPath.replaceAll("^/[^/]*/([^.]*).*$", "$1");
        Path outputDir = Paths.get(OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve(String.format("%s_%s.pdf", baseName,
                useGlyphLayoutProcessor ? "GlyphLayout" : "No_GlyphLayout"));

        try (PDDocument doc = new PDDocument();
                OutputStream outputStream = Files.newOutputStream(out)) {
            PdfBoxGlyphLayoutProcessorAwt.Options options =
                    new PdfBoxGlyphLayoutProcessorAwt.Options().useActualText();
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

            PDType0Font notoSans = glyphLayoutProcessor.loadFont(doc, this.getClass().getResourceAsStream("/fonts/noto/NotoSans-Regular.ttf"));
            PDType0Font notoSansMath = glyphLayoutProcessor.loadFont(doc, this.getClass().getResourceAsStream("/fonts/noto/NotoSansMath-Regular.ttf"));

            // Load example HTML from resources
            String html = getHtml(exampleHtmlPath);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            if (useGlyphLayoutProcessor) {
                builder.useGlyphLayoutProcessor(glyphLayoutProcessor);
            }
            builder.toStream(outputStream)
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(notoSans), "Noto Sans")
                    .useFont(new PDFontSupplier(notoSansMath), "Noto Sans Math")
                    .withHtmlContent(html, "")
                    .run();
        }
    }

    private static String getHtml(String exampleHtmlPath) throws IOException {
        try (InputStream is = PdfBoxGlyphLayoutExampleDin91379.class.getResourceAsStream(exampleHtmlPath)) {
            Objects.requireNonNull(is, "Could not find Html resource " + exampleHtmlPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            return br.lines().collect(Collectors.joining("\n"));
        }
    }
}
