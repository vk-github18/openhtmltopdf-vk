package com.openhtmltopdf.pdfbox.glyphlayout;

import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Objects;
import java.util.Set;

public class PdfBoxGlyphLayoutRendererBuilder extends PdfRendererBuilder {
    protected final PDDocument document;
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;

    public PdfBoxGlyphLayoutRendererBuilder(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor,
                                            PDDocument document) {
        this.document = document;
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }

    @Override
    public PdfRendererBuilder useFont(PDFontSupplier supplier, String fontFamily, Integer fontWeight,
                                      FontStyle fontStyle, boolean subset) {
        PDFont font = supplier.supply();
        if (!glyphLayoutProcessor.supportsFont(font)) {
            throw new IllegalArgumentException("Font " + fontFamily + " not supported. "
                    + "Load the font with PdfBoxGlyphLayoutProcessorAwt.loadFont() method.");
        }
        super.useFont(supplier, fontFamily, fontWeight, fontStyle, subset);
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

        try (InputStream inputStream = Files.newInputStream(fontFile.toPath())) {
            Objects.requireNonNull(inputStream, "Font not found: " + fontFile.getAbsolutePath());
            PDType0Font font = glyphLayoutProcessor.loadFont(document, inputStream);
            useFont(new PDFontSupplier(font), fontFamily, fontWeight, fontStyle, subset);
            return this;
        } catch (IOException | FontFormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public PdfRendererBuilder useFont(
            File fontFile,
            String fontFamily,
            Integer fontWeight,
            FontStyle fontStyle,
            boolean subset,
            Set<FSFontUseCase> fontUsedFor) {

        useFont(fontFile, fontFamily, fontWeight, fontStyle, subset);
        return this;
    }
}
