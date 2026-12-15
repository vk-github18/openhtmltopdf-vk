package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutRendererBuilder;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.visualtest.VisualTester;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.io.IOException;

/**
 *
 */
public class GlyphLayoutVisualTester extends VisualTester {

    protected PDDocument document = new PDDocument();
    protected PdfBoxGlyphLayoutProcessorAwt.Options options =
            new PdfBoxGlyphLayoutProcessorAwt
                    .Options().useActualText();
    protected PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);

    public GlyphLayoutVisualTester(String resourceHtmlPath, String pathExpectedPrimary, File pathOutput) {
        super(resourceHtmlPath, pathExpectedPrimary, pathOutput);
    }

    @Override
    protected PdfRendererBuilder createPdfRendererBuilder() {
        return new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, document);
    }
}