package com.clbs.reporting.formatter;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;

import java.io.ByteArrayOutputStream;

/**
 * Renders structured reports as a landscape PDF preserving the
 * 132-char fixed-width layout of the COBOL originals (monospaced font).
 */
public final class PdfReportFormatter {

    private final LegacyTextFormatter legacyText = new LegacyTextFormatter();

    public byte[] format(PositionReport report) {
        return pdfOf(legacyText.format(report));
    }

    public byte[] format(AuditReport report) {
        return pdfOf(legacyText.format(report));
    }

    public byte[] format(StatisticsReport report) {
        return pdfOf(legacyText.format(report));
    }

    private byte[] pdfOf(String text) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            pdf.setDefaultPageSize(PageSize.A4.rotate());
            Document document = new Document(pdf);
            PdfFont monospace = PdfFontFactory.createFont(StandardFonts.COURIER);
            for (String line : text.split("\n", -1)) {
                Paragraph paragraph = new Paragraph()
                        .setFont(monospace)
                        .setFontSize(8f)
                        .setFixedLeading(10f)
                        .setMargin(0f)
                        .setTextAlignment(TextAlignment.LEFT);
                paragraph.add(new Text(line.isEmpty() ? " " : line));
                document.add(paragraph);
            }
            document.close();
        } catch (java.io.IOException e) {
            throw new UncheckedFormatException("Failed to render PDF report", e);
        }
        return baos.toByteArray();
    }
}
