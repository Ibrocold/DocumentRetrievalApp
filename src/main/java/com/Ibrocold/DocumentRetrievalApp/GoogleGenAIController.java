package com.Ibrocold.DocumentRetrievalApp;


import com.Ibrocold.DocumentRetrievalApp.services.DocumentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class GoogleGenAIController {

    private final ChatClient chatClient;
    private final DocumentService documentService;

    public GoogleGenAIController(ChatClient chatClient, DocumentService documentService){
        this.chatClient = chatClient;
        this.documentService = documentService;
    }

    @GetMapping("/{message}")
    public ResponseEntity<String> getResponse(@PathVariable String message){
        documentService.saveDocuments();
        List<Document> documents = documentService.searchDocuments(message);

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        String response = chatClient.prompt()
                .user(u -> u.text(""" 
                Company documentation: {context}
                Employee question:     {message}
                """)
                .param("context",context)
                .param("message",message))
                .call()
                .content();
        return ResponseEntity.ok(response);
    }
}
