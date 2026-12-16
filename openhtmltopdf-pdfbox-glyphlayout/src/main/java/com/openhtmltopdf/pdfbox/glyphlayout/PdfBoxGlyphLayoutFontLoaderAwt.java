/*
 * Copyright (C) 2026 Volker Kunert
 *
 * This file is part of OpenHTMLtoPDF.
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
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */

package com.openhtmltopdf.pdfbox.glyphlayout;

import org.apache.fontbox.FontBoxFont;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.FontCache;
import org.apache.pdfbox.pdmodel.font.FontInfo;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Font loader for PdfBoxGlyphLayoutProcessorAwt.
 * <p>
 * Returns instances of PdfBoxGlyphLayoutType0Font for correct
 * computation of getStringWidth().
 * <p>
 * Instances of this class are created by PdfBoxGlyphLayoutProcessorAwt
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutFontLoaderAwt extends GlyphLayoutFontLoaderAwt {

    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;
    private boolean usePlainFontWidth;

    public static class FontOptions extends GlyphLayoutFontLoaderAwt.FontOptions
    {

        /**
         * TODO make super method public
         * @return
         */
        @Override
        protected Map<TextAttribute, Object> getTextAttributes() {
            return super.getTextAttributes();
        }

        /**
         * TODO Add to super class
         * @return
         */
        @Override
        public String toString() {
            Map<TextAttribute, Object> textAttributes = getTextAttributes();

            return String.format("FontOptions{K%dL%d}",
                    textAttributes.get(TextAttribute.KERNING),
                    textAttributes.get(TextAttribute.LIGATURES));

        }
    }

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
     * Loads the AWT font needed for layout
     *
     * @param pdType0Font PDFBox font
     * @param inputStream of the font file
     * @param fontOptions Options for font
     * @throws IOException if font can not be loaded
     * @throws FontFormatException if the font is bad
     */
    @Override
    protected void loadAwtFont(PDType0Font pdType0Font, InputStream inputStream, GlyphLayoutFontLoaderAwt.FontOptions fontOptions)
            throws FontFormatException, IOException
    {
        if (fontOptions == null)
        {
            fontOptions = new FontOptions();
        }
        if (!awtFontMap.containsKey(pdType0Font))
        {
            FontOptions fontOptions2 = (FontOptions) fontOptions;
            Font awtFont = getAwtFont(inputStream, fontOptions2, pdType0Font.getName(), fontOptions2.toString());
            awtFontMap.put(pdType0Font, awtFont);
        }
    }

    // See PdfBox FontCache
    private static class AwtFontCache {
            private final Map<String, SoftReference<Font>> cache = new ConcurrentHashMap<>();

            /**
             */
            public void put(String key, Font font)
            {
                cache.put(key, new SoftReference<>(font));
            }

            /**
             */
            public Font get(String key)
            {
                SoftReference<Font> reference = cache.get(key);
                return reference != null ? reference.get() : null;
            }
    }
    private static AwtFontCache awtFontCache = new AwtFontCache();

    protected  Font getAwtFont(InputStream inputStream, FontOptions fontOptions,
                              String fontName, String optionsString) throws IOException, FontFormatException {
        String key = fontName + optionsString;
        Font awtFont = awtFontCache.get(key);
        if (awtFont == null) {
            System.out.println("Creating font for " + key);
            awtFont = Font.createFont(Font.TRUETYPE_FONT, inputStream)
                    .deriveFont(fontOptions.getTextAttributes());
            awtFontCache.put(key, awtFont);
        }
        return awtFont;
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
