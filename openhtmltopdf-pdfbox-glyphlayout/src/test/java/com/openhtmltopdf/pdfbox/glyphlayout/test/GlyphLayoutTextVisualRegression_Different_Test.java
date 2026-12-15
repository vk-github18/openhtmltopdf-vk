package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.extend.FSObjectDrawer;
import com.openhtmltopdf.extend.FSObjectDrawerFactory;
import com.openhtmltopdf.extend.OutputDevice;
import com.openhtmltopdf.render.RenderingContext;
import com.openhtmltopdf.testlistener.PrintingRunner;
import com.openhtmltopdf.visualtest.TestSupport;
import com.openhtmltopdf.visualtest.VisualTester;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.w3c.dom.Element;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.junit.Assert.assertFalse;

/**
 * Tests having a different visual result with glyph layout
 */
@RunWith(PrintingRunner.class)
public class GlyphLayoutTextVisualRegression_Different_Test {
    protected VisualTester vtester;

    @BeforeClass
    public static void makeFontFiles() throws IOException {
        TestSupport.quietLogs();
        TestSupport.makeFontFiles();
    }

    @Before
    public void configureTester() {
        File outputDirectory = new File("target/test/visual-tests/test-output-different/");
        outputDirectory.mkdirs();

        vtester = new GlyphLayoutVisualTester(
                "/visualtest/html/text/",     /* Resource path. */
                "/visualtest/expected/text/", /* Expected resource path */
                outputDirectory
        );
    }

    private boolean run(String resource) throws IOException {
        return vtester.runTest(resource, TestSupport.WITH_FONT);
    }


    /**
     * Tests that bi-directional Arabic renders correctly (at least as far as I can compare with browser).
     */
    @Test
    public void testArabicBiDi() throws IOException {
        assertFalse(vtester.runTest("arabic-bidi", TestSupport.WITH_ARABIC));
    }

    /**
     * Tests that rtl and bidi with text-align: justify works correctly.
     */
    @Test
    public void testIssue514JustifyRtl() throws IOException {
        assertFalse(vtester.runTest("rtl-justify", TestSupport.WITH_ARABIC));
    }

    /**
     * Tests that letter-spacing property works correctly with bi-directional text.
     * Semi-related to issue 342.
     */
    @Test
    public void testLetterSpacingBidi() throws IOException {
        assertFalse(vtester.runTest("letter-spacing-bidi", TestSupport.WITH_ARABIC));
    }

    /**
     * Tests that letter spacing property works correctly with mutliple fallback fonts.
     * Issue 342.
     */
    @Test
    public void testLetterSpacingFallbackFonts() throws IOException {
        assertFalse(vtester.runTest("letter-spacing-fallback-fonts", TestSupport.WITH_EXTRA_FONT));
    }

    /**
     * Tests that text-justification works when fallback fonts are being used.
     */
    @Test
    public void testJustificationFallbackFonts() throws IOException {
        assertFalse(vtester.runTest("text-justify-fallback-fonts", TestSupport.WITH_EXTRA_FONT));
    }

    /**
     * Tests that justified text doesn't have space at the end of some lines.
     * Issue 351.
     */
    @Test
    public void testJustifySpaceAtEnd() throws IOException {
        assertFalse(vtester.runTest("text-justify-space-at-end", TestSupport.WITH_COLLAPSED_LINE_BREAKER));
    }

    /**
     * Tests that soft hyphens used as a line break are converted to visible hyphens.
     * Issue 403.
     */
    @Test
    public void testSoftHyphens() throws IOException {
        assertFalse(vtester.runTest("soft-hyphens", builder -> {
            TestSupport.WITH_COLLAPSED_LINE_BREAKER.configure(builder);
            builder.useFont(new File("target/test/visual-tests/SourceSansPro-Regular.ttf"), "ExtraFont");
        }));
    }

    private static class WatermarkDrawer implements FSObjectDrawer {
        @Override
        public Map<Shape, String> drawObject(Element e, double x, double y, double width, double height,
                                             OutputDevice outputDevice, RenderingContext ctx, int dotsPerPixel) {
            outputDevice.drawWithGraphics((float) x, (float) y, (float) width / dotsPerPixel,
                    (float) height / dotsPerPixel, (Graphics2D g2d) -> {

                        double realWidth = width / dotsPerPixel;
                        double realHeight = height / dotsPerPixel;

                        Font font;
                        try {
                            Font parent = Font.createFont(Font.TRUETYPE_FONT, new File("target/test/visual-tests/Karla-Bold.ttf"));
                            font = parent.deriveFont(20f);
                        } catch (FontFormatException | IOException e1) {
                            e1.printStackTrace();
                            throw new RuntimeException(e1);
                        }

                        Rectangle2D bounds = font.getStringBounds("OpenHTMLToPDF", g2d.getFontRenderContext());

                        g2d.setFont(font);
                        g2d.setPaint(Color.RED);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));

                        g2d.drawString("OpenHTMLToPDF",
                                (float) ((realWidth - bounds.getWidth()) / 2),
                                (float) ((realHeight - bounds.getHeight()) / 2));

                    });

            return null;
        }
    }

    private static class WatermarkDrawerFactory implements FSObjectDrawerFactory {
        @Override
        public FSObjectDrawer createDrawer(Element e) {
            if (isReplacedObject(e)) {
                return new WatermarkDrawer();
            }
            return null;
        }

        @Override
        public boolean isReplacedObject(Element e) {
            return e.getAttribute("type").equals("watermark");
        }
    }
}

