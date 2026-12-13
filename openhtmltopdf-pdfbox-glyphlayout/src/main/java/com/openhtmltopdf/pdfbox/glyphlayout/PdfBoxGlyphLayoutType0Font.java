package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.pdmodel.GlyphLayoutProcessorInterface;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.util.Objects;

/**
 * Font with correct computation of getStringWidth
 * <p>
 * Instances are created by {@link PdfBoxGlyphLayoutProcessorAwt}
 */
public class PdfBoxGlyphLayoutType0Font extends PDType0Font {
    protected final GlyphLayoutProcessorInterface glyphLayoutProcessor;
    private final float textSpaceToCharacterSpaceFactor;

    /**
     * Constructs a PdfBoxGlyphLayoutType0Font
     * @param glyphLayoutProcessor Glyph layout processor
     * @param doc document
     * @param fontBytes byte array of font
     * @param embedSubset font will be subset if true
     * @throws IOException if an I/O error occurs
     *
     * Vertical fonts are not supported, because they are not supported by AWT
     */
    protected PdfBoxGlyphLayoutType0Font(GlyphLayoutProcessorInterface glyphLayoutProcessor, PDDocument doc, byte[] fontBytes, boolean embedSubset) throws IOException {
        super(doc, fontBytes,  embedSubset, false);
        Objects.requireNonNull(glyphLayoutProcessor, "LayoutProcessor has to be not null");
        this.glyphLayoutProcessor = glyphLayoutProcessor;
        textSpaceToCharacterSpaceFactor = (float)(1.0  / getFontMatrix().getScaleX());
    }

    /**
     * Returns the width of a text set in this font with {@link PdfBoxGlyphLayoutProcessorAwt}
     * @param text text to be set
     * @return width in character space
     * @throws IOException if an I/O error occurs
     */
    @Override
    public float getStringWidth(String text) throws IOException {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        float width = glyphLayoutProcessor.getStringWidth(this, textSpaceToCharacterSpaceFactor, text);
        System.out.printf("PdfBoxGlyphLayoutType0Font: %f %s %s\n", width, this.getBaseFont(), text);
        return width;
    }
}