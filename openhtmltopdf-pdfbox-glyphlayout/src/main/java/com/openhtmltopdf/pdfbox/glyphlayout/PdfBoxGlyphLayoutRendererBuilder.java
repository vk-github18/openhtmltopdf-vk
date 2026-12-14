package com.openhtmltopdf.pdfbox.glyphlayout;

import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.GlyphLayoutProcessorInterface;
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
 */
public class PdfBoxGlyphLayoutRendererBuilder extends PdfRendererBuilder {
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;

    public PdfBoxGlyphLayoutRendererBuilder(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor,
                                            PDDocument document) {
        state.pddocument = document;
        Objects.requireNonNull(document, "document must not be null!");
        this.glyphLayoutProcessor = glyphLayoutProcessor;
        Objects.requireNonNull(glyphLayoutProcessor, "glyphLayoutProcessor must not be null!");
        state._glyphLayoutProcessor = glyphLayoutProcessor;
    }

    /**
     * Supply a PDFBox glyph layout processor to be used when rendering text.
     * Only available with module pdfbox-glyphlayout
     *
     * <p>Example:
     * <pre>
     *   Build:  mvn clean install -P pdfbox-glyphlayout
     *
     *   import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
     *   ...
     *   builder.useGlyphLayoutProcessor(new PdfBoxGlyphLayoutProcessorAwt());
     * </pre>
     *
     * @param glyphLayoutProcessor glyph layout processor for complex glyph layout, must be not null
     * @return this builder for fluent chaining
     */
    public PdfRendererBuilder useGlyphLayoutProcessor(GlyphLayoutProcessorInterface glyphLayoutProcessor) {
        Objects.requireNonNull(glyphLayoutProcessor, "glyphLayoutProcessor must be not null!");
        state._glyphLayoutProcessor = glyphLayoutProcessor;
        return this;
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
            PDType0Font font = glyphLayoutProcessor.loadFont(state.pddocument, inputStream);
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
