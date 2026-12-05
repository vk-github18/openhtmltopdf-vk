package com.openhtmltopdf.pdfbox.glyphlayout.awt;

import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutProcessorAwt;

/**
 * Glyph layout processor
 * <p>
 * uses PdfBoxGlyphLayoutFontLoaderAwt providing {@link PdfBoxGlyphLayoutType0Font} for correct
 * computation of getStringWidth
 * <p>
 * If GlyphLayoutProcessorAwt is used instead, getStringWidth will be computed with
 * the standard method and return wrong values in all cases where advanced layout changes the width.
 */
public class PdfBoxGlyphLayoutProcessorAwt extends GlyphLayoutProcessorAwt {


    public PdfBoxGlyphLayoutProcessorAwt(Options options) {
        super(options);
    }

    public PdfBoxGlyphLayoutProcessorAwt() {
    }

    @Override
    protected GlyphLayoutFontLoaderAwt createGlyphLayoutFontLoaderAwt() {
        return new PdfBoxGlyphLayoutFontLoaderAwt(this);
    }
}
