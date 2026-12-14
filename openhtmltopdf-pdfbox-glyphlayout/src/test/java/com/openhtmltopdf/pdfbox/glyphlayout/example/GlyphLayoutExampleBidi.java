package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.bidi.support.ICUBidiReorderer;
import com.openhtmltopdf.bidi.support.ICUBidiSplitter;
import com.openhtmltopdf.bidi.support.ICUBreakers;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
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
import java.util.Locale;

/**
 * Example for PdfBoxGlyphLayoutProcessorAwt for correct glyph layout
 *
 * @author Volker Kunert
 */
public class GlyphLayoutExampleBidi {

    public static void main(String[] args) throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleBidi.html";
        new GlyphLayoutExampleBidi().run(exampleHtmlPath, true);
        new GlyphLayoutExampleBidi().run(exampleHtmlPath, false);
    }

    public void run(String exampleHtmlPath, boolean useGlyphLayoutProcessor) throws IOException, FontFormatException {
        String baseName = exampleHtmlPath.replaceAll("^/[^/]*/([^.]*).*$", "$1");

        Path outputDir = Paths.get(GlyphLayoutExampleUtil.OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve(String.format("%s_%s.pdf", baseName, useGlyphLayoutProcessor ?
                "openHtmlToPdf bidi+glyph layout" :
                "openHtmlToPdf bidi+No glyph Layout"));

        try (PDDocument doc = new PDDocument();
             OutputStream outputStream = Files.newOutputStream(out)) {
            PdfBoxGlyphLayoutProcessorAwt.Options options =
                    new PdfBoxGlyphLayoutProcessorAwt
                            .Options().useActualText();

            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

            String arabicPath = "/fonts/noto/NotoSansArabic-Regular.ttf";
            PDType0Font arabic = useGlyphLayoutProcessor ?
                    GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, arabicPath)
                    : GlyphLayoutExampleUtil.loadPDType0Font(doc, arabicPath);
            String arimoPath = "/fonts/arimo/Arimo-Regular.ttf";
            PDType0Font arimo = useGlyphLayoutProcessor ?
                    GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, arimoPath)
                    : GlyphLayoutExampleUtil.loadPDType0Font(doc, arimoPath);

            String html = GlyphLayoutExampleUtil.loadHtml(exampleHtmlPath);

            PdfRendererBuilder builder;
            if (useGlyphLayoutProcessor) {
                builder = new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, doc);
                builder.useGlyphLayoutProcessor(glyphLayoutProcessor);
            } else {
                builder = new PdfRendererBuilder();
            }

            builder.toStream(outputStream)
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(arabic), "Noto Sans Arabic")
                    .useFont(new PDFontSupplier(arimo), "Arimo")
                    .withHtmlContent(html, "")
                    .useUnicodeBidiSplitter(new ICUBidiSplitter.ICUBidiSplitterFactory()) // See com.openhtmltopdf.visualtest.TestSupport.WITH_ARABIC
                    .useUnicodeBidiReorderer(new ICUBidiReorderer())
                    .useUnicodeLineBreaker(new ICUBreakers.ICULineBreaker(Locale.US)) // Overrides WITH_FONT
                    .defaultTextDirection(BaseRendererBuilder.TextDirection.LTR)
                    .run();
        }
    }
}
