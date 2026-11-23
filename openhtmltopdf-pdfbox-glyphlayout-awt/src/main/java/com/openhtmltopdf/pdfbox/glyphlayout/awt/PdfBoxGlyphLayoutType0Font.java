package com.openhtmltopdf.pdfbox.glyphlayout.awt;

import org.apache.fontbox.ttf.TTFParser;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.GlyphLayoutProcessorInterface;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.util.Objects;

/**
 * Font with correct computation of getStringWith with PdfBoxGlyphLayoutProcessor
 */
public class PdfBoxGlyphLayoutType0Font extends PDType0Font {
    private final GlyphLayoutProcessorInterface glyphLayoutProcessor;

    public PdfBoxGlyphLayoutType0Font(GlyphLayoutProcessorInterface glyphLayoutProcessor, PDDocument doc, byte[] fontBytes, boolean embedSubset, boolean vertical) throws IOException {
//        super(doc, (new TTFParser()).parse(new RandomAccessReadBuffer(fontBytes)), embedSubset, true, vertical);
        super(doc, fontBytes,  embedSubset, vertical);
        Objects.requireNonNull(glyphLayoutProcessor, "LayoutProcessor has to be not null");
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }
/*XXX
    public PdfBoxGlyphLayoutType0Font(GlyphLayoutProcessorInterface glyphLayoutProcessor, COSDictionary fontDictionary) throws IOException {
        super(fontDictionary);
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }
XXX */
// Exception in thread "main" java.lang.NullPointerException: Cannot invoke "org.apache.fontbox.ttf.CmapLookup.getGlyphId(int)" because the return value of "org.apache.pdfbox.pdmodel.font.PDType0Font.getCmapLookup()" is null
// at com.openhtmltopdf.pdfboxout.PdfBoxTextRenderer.containsCodePoint(PdfBoxTextRenderer.java:229)
//    at com.openhtmltopdf.pdfboxout.PdfBoxTextRenderer.divideIntoFontRuns(PdfBoxTextRenderer.java:276)
//    at com.openhtmltopdf.pdfboxout.PdfBoxFastOutputDevice.drawString(PdfBoxFastOutputDevice.java:478)

    @Override
    public float getStringWidth(String text) throws IOException {
        return glyphLayoutProcessor.getStringWidth((PDType0Font) this, 1.0f, text) / getFontMatrix().getScaleX();
    }
}