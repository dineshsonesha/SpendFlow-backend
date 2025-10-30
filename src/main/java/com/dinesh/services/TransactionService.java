package com.dinesh.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.dinesh.models.Transaction;
import com.dinesh.repositories.TransactionRepository;
import com.dinesh.responseWrapper.MyResponseWrapper;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.InputStreamResource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;


@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private MyResponseWrapper responseWrapper;

    public ResponseEntity<?> createTransaction(Transaction transaction) {
        Transaction saved = transactionRepository.save(transaction);
        responseWrapper.setMessage("Transaction created successfully");
        responseWrapper.setData(saved);
        return new ResponseEntity<>(responseWrapper, HttpStatus.CREATED);
    }

    public ResponseEntity<?> getTransactionsByUser(String userId) {
        List<Transaction> list = transactionRepository.findByUserId(userId);
        responseWrapper.setMessage("Transactions fetched successfully");
        responseWrapper.setData(list);
        return new ResponseEntity<>(responseWrapper, HttpStatus.FOUND);
    }

    public ResponseEntity<?> updateTransaction(Long id, Transaction newTx) {
        Transaction existing = transactionRepository.findById(id).orElse(null);
        if (existing == null) {
            responseWrapper.setMessage("Transaction Not Found");
            responseWrapper.setData(null);
            return new ResponseEntity<>(responseWrapper, HttpStatus.NOT_FOUND);
        }

        existing.setTitle(newTx.getTitle());
        existing.setAmount(newTx.getAmount());
        existing.setType(newTx.getType());
        existing.setCategory(newTx.getCategory());
        existing.setDate(newTx.getDate());
        existing.setDescription(newTx.getDescription());
        existing.setUserId(newTx.getUserId()); // ✅ ADD THIS LINE

        Transaction updated = transactionRepository.save(existing);
        responseWrapper.setMessage("Transaction updated successfully");
        responseWrapper.setData(updated);
        return new ResponseEntity<>(responseWrapper, HttpStatus.OK); // ✅ use OK, not FOUND
    }

    public ResponseEntity<?> deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
        responseWrapper.setMessage("Transaction deleted successfully");
        responseWrapper.setData(null);
        return new ResponseEntity<>(responseWrapper, HttpStatus.FOUND);
    }
    
    public ResponseEntity<?> exportTransactionsToCsv(String userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);

        if (transactions.isEmpty()) {
            responseWrapper.setMessage("No transactions found for user: " + userId);
            return new ResponseEntity<>(responseWrapper, HttpStatus.NOT_FOUND);
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVPrinter csvPrinter = new CSVPrinter(new OutputStreamWriter(out),
                     CSVFormat.DEFAULT.withHeader("ID", "Title", "Amount", "Type", "Category", "Date", "Description"))) {

            for (Transaction t : transactions) {
                csvPrinter.printRecord(
                        t.getId(),
                        t.getTitle(),
                        t.getAmount(),
                        t.getType(),
                        t.getCategory(),
                        t.getDate(),
                        t.getDescription()
                );
            }

            csvPrinter.flush();

            ByteArrayResource resource = new ByteArrayResource(out.toByteArray());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .contentLength(resource.contentLength())
                    .body(resource);

        } catch (Exception e) {
            responseWrapper.setMessage("Error exporting CSV: " + e.getMessage());
            return new ResponseEntity<>(responseWrapper, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
