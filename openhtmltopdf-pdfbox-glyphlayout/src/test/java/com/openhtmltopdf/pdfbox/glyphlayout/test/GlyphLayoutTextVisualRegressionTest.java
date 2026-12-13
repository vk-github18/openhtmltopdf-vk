package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.visualregressiontests.TextVisualRegressionTest;
import org.junit.Before;

import java.io.File;

public class GlyphLayoutTextVisualRegressionTest extends TextVisualRegressionTest {

    @Before
    public void configureTester() {
        File outputDirectory = new File("target/test/visual-tests/test-output/");

        vtester = new GlyphLayoutVisualTester(
                "/visualtest/html/text/",     /* Resource path. */
                "/visualtest/expected/text/", /* Expected resource path */
                outputDirectory
        );
    }
}
