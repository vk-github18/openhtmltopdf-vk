package com.openhtmltopdf.pdfbox.glyphlayout.awt;

import org.apache.pdfbox.pdmodel.GlyphLayoutProcessorInterface;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.util.Objects;

/**
 * Font with correct computation of getStringWith
 * <p>
 * Instances are created by {@link PdfBoxGlyphLayoutProcessorAwt}
 */
public class PdfBoxGlyphLayoutType0Font extends PDType0Font {
    protected final GlyphLayoutProcessorInterface glyphLayoutProcessor;
    private final float scale;

    protected PdfBoxGlyphLayoutType0Font(GlyphLayoutProcessorInterface glyphLayoutProcessor, PDDocument doc, byte[] fontBytes, boolean embedSubset, boolean vertical) throws IOException {
        // XXX Alternative call:  super(doc, (new TTFParser()).parse(new RandomAccessReadBuffer(fontBytes)), embedSubset, true, vertical);
        super(doc, fontBytes,  embedSubset, vertical);
        Objects.requireNonNull(glyphLayoutProcessor, "LayoutProcessor has to be not null");
        this.glyphLayoutProcessor = glyphLayoutProcessor;
        scale = (float)(1.0  / getFontMatrix().getScaleX());
    }

    @Override
    public float getStringWidth(String text) throws IOException {
        if (text == null || text.length() == 0) {
            return 0.0f;
        }
        return glyphLayoutProcessor.getStringWidth(this, scale, text);
    }
}