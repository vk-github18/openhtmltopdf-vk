/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.openhtmltopdf.pdfbox.glyphlayout.test;

import com.openhtmltopdf.pdfbox.glyphlayout.PdfBoxGlyphLayoutProcessorAwt;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutFontLoaderAwt;
import org.apache.pdfbox.glyphlayout.awt.GlyphLayoutProcessorAwt;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import org.junit.Assert;
import org.junit.Test;



import java.awt.Font;
import java.awt.FontFormatException;

import java.io.IOException;
import java.io.InputStream;

/**
 * Test of caching.
 * Without caching every creation of an awt.Font object creates a temporary file,
 * temp space is filling up for long-running programs.
 * <p>
 * With caching, only one awt.Font is created for a font and the font attributes,
 * only few temp files are needed.
 *
 * @author Volker Kunert
 */
public class GlyphLayoutAwtFontCacheTest
{
    /**
     * The test checks, that loading the same font results in the same font object,
     * and Font.createFont is called only once.
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    public void testCachingSameFont() throws IOException, FontFormatException
    {
        final int n = 2;
        Font[] awtFonts = new Font[n];
        for (int i=0; i<n; i++) {
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt();
            try (PDDocument doc = new PDDocument();
                 InputStream fontStream = GlyphLayoutAwtFontCacheTest.class
                         .getResourceAsStream("/fonts/arimo/Arimo-Regular.ttf")
            ) {
                PDType0Font font = glyphLayoutProcessor.loadFont(doc, fontStream);
                awtFonts[i] = glyphLayoutProcessor.getAwtFont(font);
            }
        }
        Assert.assertSame("Equal fonts are not identical, cache is not working", awtFonts[0], awtFonts[1]);
    }
    /**
     * The test checks, that loading the same font results in the same font object,
     * and Font.createFont is called only once.
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    public void testCachingDifferentFont() throws IOException, FontFormatException
    {
        final int n = 4;
        String[] fontPaths = new String[] {
                         "/fonts/noto/NotoSansArabic-Regular.ttf",
                          "/fonts/arimo/Arimo-Regular.ttf"};

        Font[] awtFonts = new Font[n];
        for (int i=0; i<n; i++) {
            PdfBoxGlyphLayoutProcessorAwt glyphLayoutProcessor = new PdfBoxGlyphLayoutProcessorAwt();
            try (PDDocument doc = new PDDocument();
                 InputStream fontStream = GlyphLayoutAwtFontCacheTest.class.getResourceAsStream(fontPaths[i % 2])
            ) {
                PDType0Font font = glyphLayoutProcessor.loadFont(doc, fontStream);
                awtFonts[i] = glyphLayoutProcessor.getAwtFont(font);
            }
        }
        Assert.assertNotSame("Different fonts are equal, cache is not working", awtFonts[0], awtFonts[1]);
        Assert.assertSame("Equal fonts (0,2) are not identical, cache is not working", awtFonts[0], awtFonts[2]);
        Assert.assertSame("Equal fonts (1,3) are not identical, cache is not working", awtFonts[1], awtFonts[3]);
    }

    /**
     * The test checks, that loading the same font with tha same options results in the same font object,
     * and Font.createFont is called only once. Different Options result in different font objects
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    public void testCachingDifferentOptions() throws IOException, FontFormatException
    {
        String fontPath = "/fonts/noto/NotoSerif-Regular.ttf";
        GlyphLayoutFontLoaderAwt.FontOptions[] fontOptions = new GlyphLayoutFontLoaderAwt.FontOptions[]
                {
                        new GlyphLayoutFontLoaderAwt.FontOptions(),
                        new GlyphLayoutFontLoaderAwt.FontOptions(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setLigaturesOn(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setLigaturesOn(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setKerningOn(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setKerningOn(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setLigaturesOn().setKerningOn(),
                        new GlyphLayoutFontLoaderAwt.FontOptions().setLigaturesOn().setKerningOn()
                };
        int n = fontOptions.length;

        Font[] awtFonts = new Font[fontOptions.length];
        for (int i=0; i<n; i++)
        {
            GlyphLayoutProcessorAwt glyphLayoutProcessor = new GlyphLayoutProcessorAwt();
            try (PDDocument doc = new PDDocument();
                 InputStream fontStream = GlyphLayoutAwtFontCacheTest.class.getResourceAsStream(fontPath))
            {
                PDType0Font font = glyphLayoutProcessor.loadFont(doc, fontStream,  fontOptions[i]);
                awtFonts[i] = glyphLayoutProcessor.getAwtFont(font);
            }
            if (i > 0 )
            {
                if (i % 2 == 1)
                {
                    Assert.assertSame("Equal fonts are not identical, cache is not working", awtFonts[i-1], awtFonts[i]);
                }
                else
                {
                    Assert.assertNotSame("Different fonts are identical, cache is not working", awtFonts[i-1], awtFonts[i]);
                }
            }
        }
    }
}
