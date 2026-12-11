package com.openhtmltopdf.pdfbox.glyphlayout.example;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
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
public class PdfBoxGlyphLayoutExampleBidi {

    public static void main(String[] args) throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleBidi.html";
        new PdfBoxGlyphLayoutExampleBidi().run(exampleHtmlPath);
    }

    public void run(String exampleHtmlPath) throws IOException, FontFormatException {
        String baseName = exampleHtmlPath.replaceAll("^/[^/]*/([^.]*).*$", "$1");

        Path outputDir = Paths.get(PdfBoxExampleUtil.OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path out = outputDir.resolve(String.format("%s.pdf", baseName));


        try (PDDocument doc = new PDDocument();
                OutputStream outputStream = Files.newOutputStream(out)) {
            PdfBoxGlyphLayoutProcessorAwt.Options options =
                    new PdfBoxGlyphLayoutProcessorAwt
                            .Options().useActualText()
//                            .useOpenHtmlBidi()  //TODO
//                            .setDefaultTextDirection(Font.LAYOUT_LEFT_TO_RIGHT) //TODO Immer LTR ???
                    ;
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

            PDType0Font arabic = PdfBoxExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/noto/NotoSansArabic-Regular.ttf");
            PDType0Font arimo = PdfBoxExampleUtil.loadFont(glyphLayoutProcessor, doc, "/fonts/arimo/Arimo-Regular.ttf");

            String html = PdfBoxExampleUtil.loadHtml(exampleHtmlPath);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder
                    .useGlyphLayoutProcessor(glyphLayoutProcessor)
                    .toStream(outputStream)
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(arabic), "Noto Sans Arabic")
                    .useFont(new PDFontSupplier(arimo), "Arimo")
                    .withHtmlContent(html, "")
//                    .useUnicodeBidiSplitter(new ICUBidiSplitter.ICUBidiSplitterFactory()) //TODO
//                    .useUnicodeBidiReorderer(new ICUBidiReorderer()) //TODO
//                    .defaultTextDirection(PdfRendererBuilder.TextDirection.LTR) //TODO
                    .run();
        }
    }
}
