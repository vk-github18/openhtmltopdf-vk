package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutRendererBuilder;
import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.visualtest.VisualTester;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.io.IOException;

public class GlyphLayoutVisualTester extends VisualTester implements VisualTester.BuilderConfig {

    protected PDDocument document = new PDDocument();
    protected PdfBoxGlyphLayoutProcessorAwt.Options options =
            new PdfBoxGlyphLayoutProcessorAwt
                    .Options().useActualText();
    protected PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt();

    public GlyphLayoutVisualTester(String resourceHtmlPath, String pathExpectedPrimary, File pathOutput) {
        super(resourceHtmlPath, pathExpectedPrimary, pathOutput);
    }

    protected PdfRendererBuilder createPdfRendererBuilder() {
        return new PdfBoxGlyphLayoutRendererBuilder(glyphLayoutProcessor, document);
    }

    /**
     * Implementing BuilderConfig
     *
     * @param builder
     */
    @Override
    public void configure(PdfRendererBuilder builder) {
        glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);
        document = new PDDocument();

        builder.useGlyphLayoutProcessor(glyphLayoutProcessor);
    }

    @Override
    public boolean runTest(String resource) throws IOException {
        return runTest(resource, this);
    }

    @Override
    public boolean runTest(String resource, BuilderConfig additionalBuilderConfiguration) throws IOException {
        BuilderConfig configuration = builder -> {
            this.configure(builder);
            additionalBuilderConfiguration.configure(builder);
        };
        return super.runTest(resource, configuration);
    }
}