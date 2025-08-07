package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.service.TransactionExportService;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionExportServiceImpl implements TransactionExportService {
    private final TransactionRepository transactionRepository;

    @Override
    public byte[] exportTransactionsToPdf(User user, LocalDate start, LocalDate end) {
        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, start, end);

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Transaction Report", fontTitle);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("Date Range: " + start + " to " + end));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new int[]{2, 3, 2, 2, 3});

            addPdfTableHeader(table, "Date", "Category", "Amount", "Type", "Description");

            for (Transaction tx : transactions) {
                table.addCell(tx.getDate().toString());
                table.addCell(tx.getCategory());
                table.addCell(String.valueOf(tx.getAmount()));
                table.addCell(tx.getType().name());
                table.addCell(tx.getDescription() != null ? tx.getDescription() : "-");
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }

        return out.toByteArray();
    }

    private void addPdfTableHeader(PdfPTable table, String... headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(Color.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    @Override
    public byte[] exportTransactionsToCsv(User user, LocalDate start, LocalDate end) {
        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, start, end);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(
                new OutputStreamWriter(out, "UTF-8"),
                CSVFormat.DEFAULT.withHeader("Date", "Category", "Amount", "Type", "Description"))) {

            for (Transaction tx : transactions) {
                printer.printRecord(
                        tx.getDate(),
                        tx.getCategory(),
                        tx.getAmount(),
                        tx.getType(),
                        tx.getDescription() != null ? tx.getDescription() : ""
                );
            }
            printer.flush();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export CSV", e);
        }

        return out.toByteArray();
    }
}
