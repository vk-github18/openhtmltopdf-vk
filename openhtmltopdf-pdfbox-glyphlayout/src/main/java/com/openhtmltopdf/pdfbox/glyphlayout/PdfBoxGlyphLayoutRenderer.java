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
