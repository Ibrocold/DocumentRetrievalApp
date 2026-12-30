package com.Ibrocold.DocumentRetrievalApp.services;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    public DocumentService(VectorStore vectorStore){
        this.vectorStore = vectorStore;
    }

    public void saveDocuments(){
        Map<String, Object> metadata = Map.of("category", "hr", "topic", "annual-leave");
        List<Document> documents = List.of(
                new Document("Employees receive 20 days of annual leave.",metadata),
                new Document("Employees can request annual leave through HR.",metadata),
                new Document("Unused annual leave is subject to company policy",metadata)
        );
        vectorStore.add(documents);
    }

    public List<Document> searchDocuments(String question){
        if (question == null || question.isBlank()) {
            return List.of();
        }
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .build()
        );
    }
}
