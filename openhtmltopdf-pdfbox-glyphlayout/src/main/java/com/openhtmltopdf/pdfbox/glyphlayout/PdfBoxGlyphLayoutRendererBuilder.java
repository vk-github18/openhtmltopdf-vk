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

import com.openhtmltopdf.extend.FSSupplier;
import com.openhtmltopdf.outputdevice.helper.AddedFont;
import com.openhtmltopdf.outputdevice.helper.BaseDocument;
import com.openhtmltopdf.outputdevice.helper.PageDimensions;
import com.openhtmltopdf.outputdevice.helper.UnicodeImplementation;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfBoxRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilderState;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * RendererBuilder for use with glyph layout processor.
 * Only available with module pdfbox-glyphlayout
 *
 * <p>Example:
 * <pre>
 *   Build:  mvn clean install -P pdfbox-glyphlayout
 *
 *   import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
 *   ...
 *   PdfBoxGlyphLayoutRendererBuilder builder = new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, document);
 *   ...
 * </pre>
 *
 * @author Volker Kunert
 */
public class PdfBoxGlyphLayoutRendererBuilder extends PdfRendererBuilder {
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;

    public PdfBoxGlyphLayoutRendererBuilder(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor,
                                            PDDocument document) {
        Objects.requireNonNull(document, "document must not be null!");
        state.pddocument = document;
        Objects.requireNonNull(glyphLayoutProcessor, "glyphLayoutProcessor must not be null!");
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }

    @Override
    protected PdfBoxRenderer createPdfBoxRenderer(
            BaseDocument doc,
            UnicodeImplementation unicode,
            PageDimensions pageSize,
            PdfRendererBuilderState state,
            Closeable diagnosticConsumer) {

        return new PdfBoxGlyphLayoutRenderer(glyphLayoutProcessor, doc, unicode, pageSize, state, diagnosticConsumer);
    }


    @Override
    public PdfRendererBuilder usePDDocument(PDDocument doc) {
        if (doc != state.pddocument) {
            throw new IllegalStateException("PDDocument can not be changed!");
        }
        return this;
    }


    @Override
    public PdfRendererBuilder useFont(PDFontSupplier supplier, String fontFamily, Integer fontWeight,
                                      FontStyle fontStyle, boolean subset) {
        PDFont font = supplier.supply();
        if (!glyphLayoutProcessor.supportsFont(font)) {
            throw new IllegalArgumentException("Font " + fontFamily + " not supported. "
                    + "Load the font with PdfBoxGlyphLayoutProcessorAwt.loadFont() method.");
        }
        // Use a new PDFontSupplier to avoid a second call to supplier.supply to avoid unwanted effects.
        super.useFont(new PDFontSupplier(font), fontFamily, fontWeight, fontStyle, subset);
        return this;
    }

    @Override
    public PdfRendererBuilder useFont(PDFontSupplier supplier, String fontFamily) {
        return this.useFont(supplier, fontFamily, 400, FontStyle.NORMAL, true);
    }

    @Override
    public PdfRendererBuilder useFont(
            File fontFile,
            String fontFamily,
            Integer fontWeight,
            FontStyle fontStyle,
            boolean subset) {

        useFont(fontFile, fontFamily, fontWeight, fontStyle, subset, EnumSet.of(FSFontUseCase.DOCUMENT));
        return this;
    }

    @Override
    public PdfRendererBuilder useFont(
            File fontFile,
            String fontFamily,
            Integer fontWeight,
            FontStyle fontStyle,
            boolean subset,
            Set<FSFontUseCase> fontUsedFor) {

        try (InputStream inputStream = Files.newInputStream(fontFile.toPath())) {
            Objects.requireNonNull(inputStream, "Font not found: " + fontFile.getAbsolutePath());
            PDType0Font font = glyphLayoutProcessor.loadFont(state.pddocument, inputStream);
            state._fonts.add(new AddedFont(new PDFontSupplier(font), fontWeight, fontFamily, subset, fontStyle, fontUsedFor));
            return this;
        } catch (IOException | FontFormatException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public PdfRendererBuilder useFont(
            FSSupplier<InputStream> supplier, String fontFamily) {
            return useFont(supplier, fontFamily, 400, FontStyle.NORMAL, true);
    }


    public PdfRendererBuilder useFont(
            FSSupplier<InputStream> supplier, String fontFamily, Integer fontWeight,
            FontStyle fontStyle, boolean subset) {

        return useFont(supplier, fontFamily, fontWeight, fontStyle, subset, EnumSet.of(FSFontUseCase.DOCUMENT));
    }

    public PdfRendererBuilder useFont(
            FSSupplier<InputStream> supplier, String fontFamily, Integer fontWeight,
            FontStyle fontStyle, boolean subset, Set<FSFontUseCase> useFontFlags) {
        try (InputStream inputStream = supplier.supply()) {
            PDType0Font font = glyphLayoutProcessor.loadFont(state.pddocument, inputStream);
            state._fonts.add(new AddedFont(new PDFontSupplier(font), fontWeight, fontFamily, subset, fontStyle, useFontFlags));
        } catch (IOException|FontFormatException e) {
            throw new RuntimeException(e);
        }
        return this;
    }
}

