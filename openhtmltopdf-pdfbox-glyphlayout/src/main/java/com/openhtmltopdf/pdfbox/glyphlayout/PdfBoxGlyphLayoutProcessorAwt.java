package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutProcessorAwt;
import org.apache.pdfbox.pdmodel.ContentStreamForGlyphLayoutInterface;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;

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
    private final boolean useActualText;
    private final boolean useOpenHtmlBidi;
    private final int defaultTextDirection;

    public static class Options extends GlyphLayoutProcessorAwt.Options {
        protected boolean useActualText;
        protected int defaultTextDirection;
        protected boolean useOpenHtmlBidi;


        public Options() {
        }

        public int getDefaultTextDirection() {
            return defaultTextDirection;
        }

        public Options setDefaultTextDirection(int defaultTextDirection) {
            this.defaultTextDirection = defaultTextDirection;
            return this;
        }

        public Options useOpenHtmlBidi() {
            this.useOpenHtmlBidi = true;
            return this;
        }
        public boolean getUseOpenHtmlBidi() {
            return useOpenHtmlBidi;
        }

        public Options useActualText() {
            this.useActualText = true;
            return this;
        }

        public boolean getUseActualText() {
            return this.useActualText;
        }
    }

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     * @param options options for the processor, see {@link org.apache.pdfbox.pdmodel.AbstractGlyphLayoutProcessor.Options}
     */
    public PdfBoxGlyphLayoutProcessorAwt(Options options) {
        super(options);
        this.useActualText = options.getUseActualText();
        this.useOpenHtmlBidi = options.getUseOpenHtmlBidi();
        this.defaultTextDirection = options.getDefaultTextDirection();
    }

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     */
    public PdfBoxGlyphLayoutProcessorAwt() {
        this.useActualText = false;
        this.defaultTextDirection = -1;
        this.useOpenHtmlBidi = false;
    }

    @Override
    public void showText(ContentStreamForGlyphLayoutInterface contentStream, PDType0Font font, float fontSize, String text) throws IOException {

        if (!useOpenHtmlBidi) {
            super.showText(contentStream, font, fontSize, text);
            return;
        }
        if (this.useActualText) {
            this.beginMarkedContentForActualText(contentStream, text);
        }

        this.showTextUni(contentStream, font, fontSize, text, defaultTextDirection);

        if (this.useActualText) {
            this.endMarkedContent(contentStream);
        }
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
