package org.example.AppResources;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Random;

public class Generate_Recu {
    static final DeviceRgb BLUE = new DeviceRgb(0x18, 0x5F, 0xA5);
    static final DeviceRgb GRAY_TEXT = new DeviceRgb(0x88, 0x87, 0x80);
    static final DeviceRgb LINE_COLOR = new DeviceRgb(0xE0, 0xE0, 0xE0);
    static final DeviceRgb TEXT_DARK = new DeviceRgb(0x2C, 0x2C, 0x2A);

    public boolean generer_recu(int montant, String iban) {
        try {
            int receiptId = new Random().nextInt(10000);
            LocalDate today = LocalDate.now();
            Path outputDir = Paths.get("receipts");
            Files.createDirectories(outputDir);
            Path path = outputDir.resolve("quittung_" + receiptId + "_" + today + ".pdf");

            PdfWriter writer = new PdfWriter(path.toString());
            PdfDocument pdf = new PdfDocument(writer);
            try (Document document = new Document(pdf, PageSize.A6)) {
                document.setMargins(0, 0, 0, 0);

                Table header = new Table(1).useAllAvailableWidth();
                Cell headerCell = new Cell()
                        .setBackgroundColor(BLUE)
                        .setPadding(14)
                        .setBorder(Border.NO_BORDER);
                headerCell.add(new Paragraph("EXPRESS BANK")
                        .setFontColor(ColorConstants.WHITE)
                        .setFontSize(18));
                headerCell.add(new Paragraph("Einzahlungsbeleg")
                        .setFontColor(ColorConstants.WHITE)
                        .setFontSize(10)
                        .setMarginBottom(4));
                header.addCell(headerCell);
                document.add(header);

                String[][] lignes = {
                        {"Datum", today.toString()},
                        {"IBAN", iban},
                        {"Transaktionsart", "EINZAHLUNG"},
                        {"Betrag", montant + " EUR"}
                };

                Table body = new Table(new float[]{1, 1}).useAllAvailableWidth();
                for (String[] ligne : lignes) {
                    Cell gauche = new Cell()
                            .add(new Paragraph(ligne[0])
                                    .setFontColor(GRAY_TEXT)
                                    .setFontSize(9))
                            .setBorder(Border.NO_BORDER)
                            .setBorderBottom(new SolidBorder(LINE_COLOR, 0.5f))
                            .setPaddingTop(7).setPaddingBottom(7)
                            .setPaddingLeft(10);

                    Cell droite = new Cell()
                            .add(new Paragraph(ligne[1])
                                    .setFontColor(TEXT_DARK)
                                    .setFontSize(9))
                            .setBorder(Border.NO_BORDER)
                            .setBorderBottom(new SolidBorder(LINE_COLOR, 0.5f))
                            .setTextAlignment(TextAlignment.RIGHT)
                            .setPaddingTop(7).setPaddingBottom(7)
                            .setPaddingRight(10);

                    body.addCell(gauche);
                    body.addCell(droite);
                }
                document.add(body);
            }
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
