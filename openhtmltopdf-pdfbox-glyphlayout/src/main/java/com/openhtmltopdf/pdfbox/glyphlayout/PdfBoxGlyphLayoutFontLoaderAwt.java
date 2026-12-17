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
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.Arrays;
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
