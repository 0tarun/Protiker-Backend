package com.pothikar.protikerbackend.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentPdfService {

    private static final float MARGIN = 50f;
    private static final float FONT_SIZE = 11f;
    private static final float LINE_HEIGHT = 14f;

    public byte[] generatePdf(String title, String content) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            List<String> lines = wrapLines(title + "\n\n" + content, 90);

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream stream = new PDPageContentStream(document, page);

            float y = page.getMediaBox().getHeight() - MARGIN;
            stream.beginText();
            stream.setFont(font, FONT_SIZE);
            stream.newLineAtOffset(MARGIN, y);

            for (String line : lines) {
                if (y <= MARGIN) {
                    stream.endText();
                    stream.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    stream = new PDPageContentStream(document, page);
                    y = page.getMediaBox().getHeight() - MARGIN;
                    stream.beginText();
                    stream.setFont(font, FONT_SIZE);
                    stream.newLineAtOffset(MARGIN, y);
                }
                stream.showText(sanitizeForPdf(line));
                stream.newLineAtOffset(0, -LINE_HEIGHT);
                y -= LINE_HEIGHT;
            }

            stream.endText();
            stream.close();
            document.save(output);
            return output.toByteArray();
        }
    }

    private List<String> wrapLines(String text, int maxChars) {
        List<String> lines = new ArrayList<>();
        if (text == null) {
            return lines;
        }
        for (String paragraph : text.split("\\R")) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }
            int start = 0;
            while (start < paragraph.length()) {
                int end = Math.min(start + maxChars, paragraph.length());
                if (end < paragraph.length()) {
                    int space = paragraph.lastIndexOf(' ', end);
                    if (space > start) {
                        end = space;
                    }
                }
                lines.add(paragraph.substring(start, end).trim());
                start = end;
                while (start < paragraph.length() && paragraph.charAt(start) == ' ') {
                    start++;
                }
            }
        }
        return lines;
    }

    private String sanitizeForPdf(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('\t', ' ');
    }
}
