package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;

/**
 * Font loader for PdfBoxGlyphLayoutProcessorAwt.
 * <p>
 * Returns instances of PdfBoxGlyphLayoutType0Font for correct
 * computation of getStringWidth().
 * <p>
 * Instances of this class are created by PdfBoxGlyphLayoutProcessorAwt
 */
public class PdfBoxGlyphLayoutFontLoaderAwt extends GlyphLayoutFontLoaderAwt {

    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;
    private boolean usePlainFontWidth;

    /**
     * Create a PdfBoxGlyphLayoutFontLoaderAwt
     *
     * @param glyphLayoutProcessor glyph layout processor to be used
     */
    protected PdfBoxGlyphLayoutFontLoaderAwt(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor) {
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }

    protected PdfBoxGlyphLayoutFontLoaderAwt setUsePlainFontWidth(boolean usePlainFontWidth) {
        this.usePlainFontWidth = usePlainFontWidth;
        return this;
    }

    /**
     * Load the PDType0Font
     * can be overridden by subclasses
     * <p>
     * vertical is not supported by AWT
     *
     * @param pdDocument document
     * @param fontBytes  byte array of font
     * @param embedSubset font will be subsetted if true
     * @return new PdfBoxGlyphLayoutType0Font for correct computation of string width
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected PDType0Font loadPDType0Font(PDDocument pdDocument, byte[] fontBytes,
                                          boolean embedSubset) throws IOException {

        if (!usePlainFontWidth) {
            return new PdfBoxGlyphLayoutType0Font(glyphLayoutProcessor, pdDocument, fontBytes,
                    embedSubset);
        } else {
            return super.loadPDType0Font(pdDocument, fontBytes, embedSubset);
        }
    }
}
