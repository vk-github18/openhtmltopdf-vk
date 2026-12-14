package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.bidi.support.ICUBidiReorderer;
import com.openhtmltopdf.bidi.support.ICUBidiSplitter;
import com.openhtmltopdf.bidi.support.ICUBreakers;
import com.openhtmltopdf.css.constants.IdentValue;
import com.openhtmltopdf.extend.FontContext;
import com.openhtmltopdf.extend.TextRenderer;
import com.openhtmltopdf.extend.impl.FSNoOpCacheStore;
import com.openhtmltopdf.layout.SharedContext;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutRendererBuilder;
import com.openhtmltopdf.pdfbox.glyphlayout.example.GlyphLayoutExampleUtil;
import com.openhtmltopdf.pdfbox.glyphlayout.example.GlyphLayoutExampleBidi;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfBoxFSFont;
import com.openhtmltopdf.pdfboxout.PdfBoxFontResolver;
import com.openhtmltopdf.pdfboxout.PdfBoxRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.junit.Assert;
import org.junit.Test;

import java.awt.FontFormatException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Tests for PdfBoxGlyphLayoutProcessorAwt
 */
public class GlyphLayoutTest {
    private static final float WIDTH_TOLERANCE = 1f;
    public static final String OUTPUT_DIR_NAME = "target/glyphlayout-test";

    /**
     * Smoke test: rendering a long DIN 91379 document should create several pages and complete successfully.
     */
    @Test
    public void testComplexTextRendersAcrossShadowPages() throws Exception {
        String exampleHtmlPath = "/html/GlyphLayoutExampleDin91379Arimo.html";

        Path outputDir = Paths.get(OUTPUT_DIR_NAME);
        Files.createDirectories(outputDir);
        Path output = outputDir.resolve("testComplexTextRendersAcrossShadowPages.pdf");

        try (InputStream is = GlyphLayoutExampleBidi.class.getResourceAsStream(exampleHtmlPath)) {
            Objects.requireNonNull(is, "Could not find Html resource " + exampleHtmlPath);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String lines = br.lines().filter(s -> !s.matches("</?html.*")).collect(Collectors.joining("\n"));
                String html = "<html lang=\"en\" xmlns=\"http://www.w3.org/1999/html\">\n" + lines + lines + "\n</html>\n";

                try (InputStream fontIs = getClass().getResourceAsStream("/fonts/arimo/Arimo-Regular.ttf")) {
                    Assert.assertNotNull("Arimo font resource missing", fontIs);

                    try (PDDocument doc = new PDDocument();
                         java.io.OutputStream outputStream = Files.newOutputStream(output)) {
                        PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt();
                        PDType0Font arimo = glyphLayoutProcessor.loadFont(doc, fontIs);

                        PdfRendererBuilder builder = new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, doc);
                        builder.toStream(outputStream)
                                .usePDDocument(doc)
                                .useFont(new PDFontSupplier(arimo), "Arimo")
                                .withHtmlContent(html, "")
                                .run();

                        Assert.assertTrue("Glyph layout rendering should create more than one page for long content", doc.getNumberOfPages() > 2);
                    }
                }
            }
        }
    }

    private void testWidth(String text, String fontResource, String fontName, boolean shouldEqual, String assertionMessage) throws IOException, FontFormatException {

        int widthNoProcessor = computeWidth(text, fontResource, fontName, false);
        int widthWithProcessor = computeWidth(text, fontResource, fontName, true);

        System.out.printf("%s no=%d with=%d\n", assertionMessage, widthNoProcessor, widthWithProcessor);

        if (shouldEqual) {
            Assert.assertEquals(assertionMessage, widthNoProcessor, widthWithProcessor, WIDTH_TOLERANCE);
        } else {
            Assert.assertNotEquals(assertionMessage, widthNoProcessor, widthWithProcessor, WIDTH_TOLERANCE);
        }
    }

    private int computeWidth(String text, String fontResource, String fontName,
                           boolean useGlyphLayoutProcessor) throws IOException, FontFormatException {

        try (PDDocument doc = new PDDocument()) {
            PDType0Font font;
            PdfRendererBuilder builder;

            if (useGlyphLayoutProcessor) {
                PdfBoxGlyphLayoutProcessorAwt.Options options =
                        new PdfBoxGlyphLayoutProcessorAwt.Options().useActualText();
                PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);
                font = glyphLayoutProcessor.loadFont(doc, fontResource);
                builder = new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, doc);
            } else {
                font = GlyphLayoutExampleUtil.loadPDType0Font(doc, fontResource);
                builder = new PdfRendererBuilder();
            }

            try (PdfBoxRenderer renderer = builder
                    .usePDDocument(doc)
                    .useFont(new PDFontSupplier(font), fontName)
                    .useUnicodeBidiSplitter(new ICUBidiSplitter.ICUBidiSplitterFactory()) // See com.openhtmltopdf.visualtest.TestSupport.WITH_ARABIC
                    .useUnicodeBidiReorderer(new ICUBidiReorderer())
                    .useUnicodeLineBreaker(new ICUBreakers.ICULineBreaker(Locale.US)) // Overrides WITH_FONT
                    .defaultTextDirection(BaseRendererBuilder.TextDirection.LTR)
                    .buildPdfRenderer()) {

                PDFontSupplier fontSupplier = new PDFontSupplier(font);

                PdfBoxFSFont fsFont = new PdfBoxFSFont(
                        Collections.singletonList(new PdfBoxFontResolver.FontDescription(
                                doc, fontSupplier, IdentValue.NORMAL, 400,
                                fontName, false, false,
                                FSNoOpCacheStore.INSTANCE)), 24f);

                SharedContext sharedContext = renderer.getSharedContext();
                TextRenderer textRenderer = sharedContext.getTextRenderer();

                return textRenderer.getWidth(new FontContext() {}, fsFont, text);
            }
        }
    }

    @Test
    public void getWidthDiffersWhenGlyphLayoutProcessorIsEnabled() throws Exception {
        String arabicLigature = "\u0644\u0627"; // "لا" (lam + alef ligature)

        testWidth(arabicLigature, "/fonts/noto/NotoSansArabic-Regular.ttf", "Noto Sans Arabic",
                false, "Width should differ when glyph layout processing is enabled for shaped Arabic text");

    }

    @Test
    public void getWidthDiffersForArabicTextWhenGlyphLayoutProcessorIsEnabled() throws Exception {
        String arabicText =  "نحن الآن في شهر رمضان 1447 هجري";

        testWidth(arabicText, "/fonts/noto/NotoSansArabic-Regular.ttf", "Noto Sans Arabic",
                false, "Arabic word width should differ when glyph shaping is active");
    }

    @Test
    public void getWidthEqualsForLetterA() throws Exception {
        testWidth("A", "/fonts/arimo/Arimo-Regular.ttf", "Arimo",
                true, "Width should be equal when glyph layout processing is enabled for the letter A");
    }

    @Test
    public void getKnownWidthEqualsForLetterA() throws Exception {
        int knownWidth = 16;
        int width = computeWidth("A", "/fonts/arimo/Arimo-Regular.ttf", "Arimo", true);
        Assert.assertEquals("Width of 'A' should equal the known width.", knownWidth, width, WIDTH_TOLERANCE);
    }

    @Test
    public void getWidthStaysStableForCombiningMarks() throws Exception {
        testWidth("A\u030B", "/fonts/arimo/Arimo-Regular.ttf", "Arimo",
                true, "Combining diacritical marks should not change measurement when shaping is active");
    }
}
