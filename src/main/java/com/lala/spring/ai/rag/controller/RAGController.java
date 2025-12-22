package com.lala.spring.ai.rag.controller;

import com.lala.spring.ai.rag.service.rag.DocumentIngestionService;
import com.lala.spring.ai.rag.service.rag.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rag")
public class RAGController {
    private final DocumentIngestionService documentIngestionService;
    private final RagService ragService;
    public RAGController(DocumentIngestionService documentIngestionService, RagService ragService){
        this.documentIngestionService = documentIngestionService;
        this.ragService = ragService;
    }

    @GetMapping("/ask-question")
    public ResponseEntity<String> askQuestion(@RequestParam("question") String question,@RequestParam("file")
    MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            if (filename != null && filename.endsWith(".pdf")) {
                documentIngestionService.ingestPDFDocument(file.getResource());
            } else {
                documentIngestionService.ingestTextDocument(file.getResource());
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error while ingesting document: " + e.getMessage());
        }
        String answer = ragService.getAnswer(question);
        return ResponseEntity.ok(answer);
    }

}
