package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutProcessorAwt;

/**
 * Glyph layout processor
 * <p>
 * Uses PdfBoxGlyphLayoutFontLoaderAwt providing {@link PdfBoxGlyphLayoutType0Font} for correct
 * computation of getStringWidth
 * <p>
 * If GlyphLayoutProcessorAwt is used instead, getStringWidth will be computed with
 * the standard method and return wrong values in all cases where advanced layout changes the width.
 * <p>
 * Use one processor only in one thread, create a new processor for a new thread.
 * The processor can be reused for other documents using the same fonts in the same thread.
 */
public class PdfBoxGlyphLayoutProcessorAwt extends GlyphLayoutProcessorAwt {

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     * @param options options for the processor, see {@link org.apache.pdfbox.pdmodel.AbstractGlyphLayoutProcessor.Options}
     */
    public PdfBoxGlyphLayoutProcessorAwt(Options options) {
        super(options);
    }

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     */
    public PdfBoxGlyphLayoutProcessorAwt() {
    }

    /**
     * Create a new instance of a subclass of GlyphLayoutFontLoaderAwt to load the fonts
     * @return new PdfBoxGlyphLayoutFontLoaderAwt
     */
    @Override
    protected GlyphLayoutFontLoaderAwt createGlyphLayoutFontLoaderAwt() {
        return new PdfBoxGlyphLayoutFontLoaderAwt(this);
    }
}
