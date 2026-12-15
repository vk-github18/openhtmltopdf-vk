/*
 * Copyright (C) 2026 Volker Kunert
 *
 * This file is part of OpenHTMLtoPDF.
 *
 * https://github.com/openhtmltopdf/openhtmltopdf
 *
 * This program is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 2.1 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for details.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */

package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutProcessorAwt;
import org.apache.pdfbox.pdmodel.AbstractGlyphLayoutProcessor;
import org.apache.pdfbox.pdmodel.ContentStreamForGlyphLayoutInterface;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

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
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutProcessorAwt extends GlyphLayoutProcessorAwt {
    protected PdfBoxGlyphLayoutFontLoaderAwt glyphLayoutFontLoaderAwt;

    private final boolean useActualText;
    private final boolean useGlyphLayoutBidi;
    private final boolean usePlainFontWidth;
    private final int defaultTextDirection;

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     *
     * @param options options for the processor, see {@link org.apache.pdfbox.pdmodel.AbstractGlyphLayoutProcessor.Options}
     */
    public PdfBoxGlyphLayoutProcessorAwt(Options options) {
        super(options);
        this.useActualText = options.getUseActualText();
        this.useGlyphLayoutBidi = options.getUseGlyphLayoutBidi();
        this.usePlainFontWidth = options.getUsePlainFontWidth();
        this.defaultTextDirection = options.getDefaultTextDirection();

        glyphLayoutFontLoaderAwt.setUsePlainFontWidth(usePlainFontWidth);
    }

    /**
     * Create a new PdfBoxGlyphLayoutProcessorAwt
     */
    public PdfBoxGlyphLayoutProcessorAwt() {
        Options options = new Options();
        this.useActualText = options.getUseActualText();
        this.defaultTextDirection = options.getDefaultTextDirection();
        this.useGlyphLayoutBidi = options.getUseGlyphLayoutBidi();
        this.usePlainFontWidth = options.getUsePlainFontWidth();
    }

    @Override
    public void showText(ContentStreamForGlyphLayoutInterface contentStream,
                         PDType0Font font, float fontSize, String text) throws IOException {

        if (useGlyphLayoutBidi) {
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
     *
     * @return new PdfBoxGlyphLayoutFontLoaderAwt
     */
    @Override
    protected org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt createGlyphLayoutFontLoaderAwt() {
        glyphLayoutFontLoaderAwt =  new PdfBoxGlyphLayoutFontLoaderAwt(this);
        return glyphLayoutFontLoaderAwt;
    }

    public static class Options extends AbstractGlyphLayoutProcessor.Options {
        protected boolean useActualText = false;
        protected int defaultTextDirection = Font.LAYOUT_LEFT_TO_RIGHT;
        protected boolean useGlyphLayoutBidi = false;
        protected boolean usePlainFontWidth = false;

        public Options() {
        }

        public int getDefaultTextDirection() {
            return defaultTextDirection;
        }

        public Options setDefaultTextDirection(int defaultTextDirection) {
            this.defaultTextDirection = defaultTextDirection;
            return this;
        }

        public Options useGlyphLayoutBidi() {
            this.useGlyphLayoutBidi = true;
            return this;
        }

        public boolean getUseGlyphLayoutBidi() {
            return useGlyphLayoutBidi;
        }

        public Options usePlainFontWidth() {
            this.usePlainFontWidth = true;
            return this;
        }

        public boolean getUsePlainFontWidth() {
            return usePlainFontWidth;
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
     * Load a font
     * @param doc document
     * @param path path for font file
     * @return loaded font
     * @throws IOException if an I/O error occurs
     * @throws FontFormatException in case of font format exception
     */
    public PDType0Font loadFont(PDDocument doc, String path) throws IOException, FontFormatException {
        return loadFont(doc, path, null);
    }

    /**
     * Load a font
     * @param doc document
     * @param path path for font file
     * @param options font options
     * @return loaded font
     * @throws IOException if an I/O error occurs
     * @throws FontFormatException in case of font format exception
     */
    public PDType0Font loadFont(PDDocument doc, String path, PdfBoxGlyphLayoutFontLoaderAwt.FontOptions options) throws IOException, FontFormatException {
        try (InputStream inputStream = PdfBoxGlyphLayoutProcessorAwt.class.getResourceAsStream(path)) {
            Objects.requireNonNull(inputStream, "Font not found: " + path);
            return loadFont(doc, inputStream, options);
        }
    }
}
