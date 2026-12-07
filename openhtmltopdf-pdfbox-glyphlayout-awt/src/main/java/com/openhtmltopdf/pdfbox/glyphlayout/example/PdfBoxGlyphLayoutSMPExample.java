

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
 * Examples for Supplementary Multilingual Plane with GlyphLayoutProcessorAwt that require a
 * representation with two characters in Java. This is not a new functionality but a regression test
 * that needs to be checked. (Output is identical with plain OpenHtmlToPdf)
 *
 * @author Volker Kunert
 */
class PdfBoxGlyphLayoutSMPExample
{
    public static final String OUTPUT_DIR_NAME = "openhtmltopdf-pdfbox-glyphlayout-awt/target/glyphlayout-example";

    public static void main(String[] args) throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleSMP.html";
        new PdfBoxGlyphLayoutSMPExample().run(exampleHtmlPath);
    }

    public void run(String exampleHtmlPath) throws IOException, FontFormatException {
        String baseName = exampleHtmlPath.replaceAll("^/[^/]*/([^.]*).*$", "$1");

        Path outputDir = Paths.get(OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve(String.format("%s.pdf", baseName));


        try (PDDocument doc = new PDDocument();
             OutputStream outputStream = Files.newOutputStream(out)) {
            PdfBoxGlyphLayoutProcessorAwt.Options options =
                    new PdfBoxGlyphLayoutProcessorAwt.Options().useActualText();
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

            PDType0Font notoSans = glyphLayoutProcessor.loadFont(doc, this.getClass().getResourceAsStream("/fonts/noto/NotoSans-Regular.ttf"));
            PDType0Font notoSansMath = glyphLayoutProcessor.loadFont(doc, this.getClass().getResourceAsStream("/fonts/noto/NotoSansMath-Regular.ttf"));

            // Load example HTML from resources
            InputStream is = PdfBoxGlyphLayoutSMPExample.class.getResourceAsStream(exampleHtmlPath);
            Objects.requireNonNull(is, "Could not find Html resource " + exampleHtmlPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String html = br.lines().collect(Collectors.joining("\n"));

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useGlyphLayoutProcessor(glyphLayoutProcessor)
                    .toStream(outputStream)
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(notoSans), "Noto Sans")
                    .useFont(new PDFontSupplier(notoSansMath), "Noto Sans Math")
                    .withHtmlContent(html, "")
                    .run();
        }
    }
}
