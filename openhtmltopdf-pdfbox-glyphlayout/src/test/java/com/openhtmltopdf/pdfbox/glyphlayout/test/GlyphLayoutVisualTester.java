package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import com.openhtmltopdf.pdfbox.glyphlayout.example.GlyphLayoutExampleUtil;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.visualtest.VisualTester;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.File;
import java.io.IOException;

public class GlyphLayoutVisualTester extends VisualTester implements VisualTester.BuilderConfig {

    protected PDDocument document;

    public GlyphLayoutVisualTester(String resourceHtmlPath, String pathExpectedPrimary, File pathOutput) {
        super(resourceHtmlPath, pathExpectedPrimary, pathOutput);
    }

    protected PdfRendererBuilder createPdfRendererBuilder() {
        return new GlyphLayoutRendererBuilder(document);
    }

    /**
     * Implementing BuilderConfig
     *
     * @param builder
     */
    @Override
    public void configure(PdfRendererBuilder builder) {
        PdfBoxGlyphLayoutProcessorAwt.Options options =
                new PdfBoxGlyphLayoutProcessorAwt
                        .Options().useActualText();

        PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt(options);
        PDDocument doc = new PDDocument();

        String arabicPath = "/fonts/noto/NotoSansArabic-Regular.ttf";
        PDType0Font arabic =
                GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, arabicPath);
        String arimoPath = "/fonts/arimo/Arimo-Regular.ttf";
        PDType0Font arimo =
                GlyphLayoutExampleUtil.loadFont(glyphLayoutProcessor, doc, arimoPath);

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
        super.runTest(resource, configuration);
    }
}