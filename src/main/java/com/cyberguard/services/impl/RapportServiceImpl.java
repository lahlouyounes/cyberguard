package com.cyberguard.services.impl;

import com.cyberguard.models.Incident;
import com.cyberguard.services.RapportService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RapportServiceImpl implements RapportService {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void exporterPdf(List<Incident> incidents, Path fichier) throws IOException {
        Document document = new Document(PageSize.A4.rotate());
        try (OutputStream sortie = Files.newOutputStream(fichier)) {
            PdfWriter.getInstance(document, sortie);
            document.open();
            document.add(new Paragraph("CyberGuard – Rapport des incidents",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph("Édité le " + LocalDate.now().format(DATE)
                    + " – " + incidents.size() + " incident(s)"));

            PdfPTable table = new PdfPTable(new float[] {1, 4, 2, 2, 2, 3, 5});
            table.setWidthPercentage(100);
            table.setSpacingBefore(12);
            table.setHeaderRows(1);
            Font gras = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            for (String titre : new String[] {"N°", "Titre", "Priorité", "Statut", "Date", "Technicien", "Solution"}) {
                PdfPCell cellule = new PdfPCell(new Phrase(titre, gras));
                cellule.setBackgroundColor(new Color(220, 235, 250));
                table.addCell(cellule);
            }
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 9);
            for (Incident i : incidents) {
                for (String valeur : new String[] {String.valueOf(i.getId()), i.getTitre(),
                        i.getPriorite().toString(), i.getStatut().toString(), i.getDateCreation().format(DATE),
                        i.getTechnicien() == null ? "—" : i.getTechnicien(),
                        i.getSolution() == null ? "—" : i.getSolution()}) {
                    table.addCell(new Phrase(valeur, normal));
                }
            }
            document.add(table);
            document.close(); // écrit la fin du PDF avant la fermeture du flux
        } catch (DocumentException e) {
            throw new IOException("Création du PDF impossible", e);
        }
    }
}
