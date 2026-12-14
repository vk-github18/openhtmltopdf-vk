

package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutRendererBuilder;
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
 * Examples for Supplementary Multilingual Plane with GlyphLayoutProcessorAwt that require a
 * representation with two characters in Java. This is not a new functionality but a regression test
 * that needs to be checked. (Output is identical with plain OpenHtmlToPdf)
 *
 * @author Volker Kunert
 */
class GlyphLayoutSMPExample
{
    public static void main(String[] args) throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleSMP.html";
        new GlyphLayoutSMPExample().run(exampleHtmlPath);
    }

    public void run(String exampleHtmlPath) throws IOException, FontFormatException {
        String baseName = exampleHtmlPath.replaceAll("^/[^/]*/([^.]*).*$", "$1");

        Path outputDir = Paths.get(GlyphLayoutExampleUtil.OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve(String.format("%s.pdf", baseName));


        try (PDDocument doc = new PDDocument();
             OutputStream outputStream = Files.newOutputStream(out)) {
            PdfBoxGlyphLayoutProcessorAwt.Options options =
                    new PdfBoxGlyphLayoutProcessorAwt.Options().useActualText();
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

            PDType0Font notoSans = GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/noto/NotoSans-Regular.ttf");
            PDType0Font notoSansMath = GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/noto/NotoSansMath-Regular.ttf");

            String html = GlyphLayoutExampleUtil.loadHtml(exampleHtmlPath);

            PdfRendererBuilder builder = new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, doc);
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
