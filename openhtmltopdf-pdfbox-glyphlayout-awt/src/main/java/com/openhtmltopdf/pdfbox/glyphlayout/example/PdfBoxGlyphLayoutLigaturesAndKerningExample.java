

package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.awt.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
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
 * Examples for ligatures and kerning
 *
 * The default processing of GlyphLayoutProcessor is with ligatures and kerning disabled.
 * You can enable ligatures and kerning using FontOptions, see below.
 *
 * @author Volker Kunert
 */
class PdfBoxGlyphLayoutLigaturesAndKerningExample
{
    public static final String OUTPUT_DIR_NAME = "openhtmltopdf-pdfbox-glyphlayout-awt/target/glyphlayout-example";

    public static void main(String[] args) throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleKerningAndLigatures.html";
        new PdfBoxGlyphLayoutLigaturesAndKerningExample().run(exampleHtmlPath);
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

            PDType0Font notoSerif = glyphLayoutProcessor.loadFont(doc, this.getClass().getResourceAsStream("/fonts/noto/NotoSerif-Regular.ttf"));
            PDType0Font notoSerifKerning = glyphLayoutProcessor.loadFont(doc,
                    this.getClass().getResourceAsStream("/fonts/noto/NotoSerif-Regular.ttf"),
                    new GlyphLayoutFontLoaderAwt.FontOptions().setKerningOn());

            PDType0Font notoSerifLigatures = glyphLayoutProcessor.loadFont(doc,
                    this.getClass().getResourceAsStream("/fonts/noto/NotoSerif-Regular.ttf"),
                    new GlyphLayoutFontLoaderAwt.FontOptions().setLigaturesOn());

            PDType0Font notoSerifKerningLigatures = glyphLayoutProcessor.loadFont(doc,
                    this.getClass().getResourceAsStream("/fonts/noto/NotoSerif-Regular.ttf"),
                    new GlyphLayoutFontLoaderAwt.FontOptions().setKerningOn().setLigaturesOn());

            // Load example HTML from resources
            InputStream is = PdfBoxGlyphLayoutLigaturesAndKerningExample.class.getResourceAsStream(exampleHtmlPath);
            Objects.requireNonNull(is, "Could not find Html resource " + exampleHtmlPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String html = br.lines().collect(Collectors.joining("\n"));

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useGlyphLayoutProcessor(glyphLayoutProcessor)
                    .toStream(outputStream)
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(notoSerif), "Noto Serif")
                    .useFont(new PDFontSupplier(notoSerifKerning), "Noto Serif Kerning")
                    .useFont(new PDFontSupplier(notoSerifLigatures), "Noto Serif Ligatures")
                    .useFont(new PDFontSupplier(notoSerifKerningLigatures), "Noto Serif Kerning Ligatures")
                    .withHtmlContent(html, "")
                    .run();
        }
    }
}
