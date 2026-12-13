package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.GlyphLayoutProcessorInterface;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Font with correct computation of getStringWidth
 * <p>
 * Instances are created by {@link PdfBoxGlyphLayoutProcessorAwt}
 */
public class DebugPdfBoxType0Font extends PDType0Font {

    /**
     * Constructs a DebugPdfBoxType0Font
     * @param doc document
     * @param fontBytes byte array of font
     * @param embedSubset font will be subset if true
     * @throws IOException if an I/O error occurs
     *
     * Vertical fonts are not supported, because they are not supported by AWT
     */
    public DebugPdfBoxType0Font(PDDocument doc, byte[] fontBytes, boolean embedSubset) throws IOException {
        super(doc, fontBytes,  embedSubset, false);
    }
    /**
     * Constructs a DebugPdfBoxType0Font
     * @param doc document
     * @param is input stream for font
     * @param embedSubset font will be subset if true
     * @throws IOException if an I/O error occurs
     *
     * Vertical fonts are not supported, because they are not supported by AWT
     */

    public DebugPdfBoxType0Font(PDDocument doc, InputStream is, boolean embedSubset) throws IOException {
        super(doc, IOUtils.toByteArray(is),  embedSubset, false);
    }

    /**
     * Returns the width of a text set in this font with {@link PdfBoxGlyphLayoutProcessorAwt}
     * @param text text to be set
     * @return width in character space
     * @throws IOException if an I/O error occurs
     */
    @Override
    public float getStringWidth(String text) throws IOException {
        float width = super.getStringWidth(text);
        System.out.printf("DebugPdfBoxType0Font: %f %s %s\n", width, this.getBaseFont(), text);
        return width;
    }
}