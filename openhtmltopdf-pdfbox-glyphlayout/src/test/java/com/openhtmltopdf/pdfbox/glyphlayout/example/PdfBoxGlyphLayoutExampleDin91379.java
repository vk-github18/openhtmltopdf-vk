package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.FontFormatException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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

            PDType0Font notoSans = PdfBoxExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/noto/NotoSans-Regular.ttf");
            PDType0Font notoSansMath = PdfBoxExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/noto/NotoSansMath-Regular.ttf");

            String html = PdfBoxExampleUtil.loadHtml(exampleHtmlPath);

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
}
