package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfbox.glyphlayout.example.GlyphLayoutExampleUtil;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class GlyphLayoutRendererBuilder extends PdfRendererBuilder {
    protected final PDDocument document;
    protected final PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor;

    public GlyphLayoutRendererBuilder(PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor,
                                      PDDocument document) {
        this.document = document;
        this.glyphLayoutProcessor = glyphLayoutProcessor;
    }

    public PdfRendererBuilder useFont(
            File fontFile,
            String fontFamily,
            Integer fontWeight,
            FontStyle fontStyle,
            boolean subset) {

        try (InputStream inputStream = Files.newInputStream(fontFile.toPath());) {
            Objects.requireNonNull(inputStream, "Font not found: " + fontFile.getAbsolutePath());
            PDType0Font font = glyphLayoutProcessor.loadFont(document, inputStream);
            useFont(new PDFontSupplier(font), fontFamily, fontWeight, fontStyle, subset);
            return this;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (FontFormatException e) {
            throw new RuntimeException(e);
        }
    }


    public PdfRendererBuilder useFont(
            File fontFile,
            String fontFamily,
            Integer fontWeight,
            FontStyle fontStyle,
            boolean subset,
            Set<FSFontUseCase> fontUsedFor) {

        try (InputStream inputStream = Files.newInputStream(fontFile.toPath());) {
            Objects.requireNonNull(inputStream, "Font not found: " + fontFile.getAbsolutePath());
            PDType0Font font = glyphLayoutProcessor.loadFont(document, inputStream);
            useFont(new PDFontSupplier(font), fontFamily, fontWeight, fontStyle, subset);
            return this;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (FontFormatException e) {
            throw new RuntimeException(e);
        }
    }
}
