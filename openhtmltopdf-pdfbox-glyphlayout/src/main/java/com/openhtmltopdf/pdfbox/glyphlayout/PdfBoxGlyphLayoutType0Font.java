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

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.util.Objects;

/**
 * Font for glyph layout with correct computation of getStringWidth
 * <p>
 * Instances are created by {@link PdfBoxGlyphLayoutProcessorAwt}
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutType0Font extends PDType0Font {
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;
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
    protected PdfBoxGlyphLayoutType0Font(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor, PDDocument doc, byte[] fontBytes, boolean embedSubset) throws IOException {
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
        return glyphLayoutProcessor.getStringWidth(this, textSpaceToCharacterSpaceFactor, text);
    }
}
