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

import com.openhtmltopdf.outputdevice.helper.BaseDocument;
import com.openhtmltopdf.outputdevice.helper.PageDimensions;
import com.openhtmltopdf.outputdevice.helper.UnicodeImplementation;
import com.openhtmltopdf.pdfboxout.PdfBoxRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilderState;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.Closeable;
import java.io.IOException;

/**
 * Extension of PdfBoxRenderer for glyph layout
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutRenderer extends PdfBoxRenderer {
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;
    /**
     * This method is constantly changing as options are added to the builder.
     *
     * @param doc
     * @param unicode
     * @param pageSize
     * @param state
     * @param diagnosticConsumer
     */
    protected PdfBoxGlyphLayoutRenderer(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor,
                                        BaseDocument doc, UnicodeImplementation unicode, PageDimensions pageSize, PdfRendererBuilderState state, Closeable diagnosticConsumer) {
        super(doc, unicode, pageSize, state, diagnosticConsumer);
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }

    @Override
    protected PDPageContentStream createPDPageContentStream(PDDocument document, PDPage sourcePage, PDPageContentStream.AppendMode appendContent,
                                                            boolean compress) throws IOException {
        PDPageContentStream cs = new PDPageContentStream(document, sourcePage, appendContent, compress);
        if (glyphLayoutProcessor != null) {
            cs.setGlyphLayoutProcessor(glyphLayoutProcessor);
        }
        return cs;
    }
}
