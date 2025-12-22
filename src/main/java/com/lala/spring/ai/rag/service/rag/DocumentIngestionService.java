package com.lala.spring.ai.rag.service.rag;
/*
    * Document Service to handle document related operations Matlab this will run and convert given document to chunks
    * and store in vector database
 */
import ch.qos.logback.core.net.SyslogOutputStream;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    /*
     Technically we have already given Embedding Model in VectorStore Check VectorStoreConfig
     However it is recommend by SpringAI to inject here may in future they have to use it using reflection
     */
    private final EmbeddingModel embeddingModel;

    public DocumentIngestionService(VectorStore vectorStore, EmbeddingModel embeddingModel){
        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
    }

    public void ingestTextDocument(Resource resource){
        ingest(resource, r -> new TextReader(r).read(), "Text Document");
    }

    public void ingestPDFDocument(Resource resource){
        ingest(resource, r -> new PagePdfDocumentReader(r).read(), "PDF Document");
    }

    private void ingest(Resource resource, Function<Resource, List<Document>> readerFactory, String type) {
        System.out.println("Ingesting " + type + ": " + resource.getFilename());
        List<Document> documents = readerFactory.apply(resource);
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(documents);
        vectorStore.add(chunks);
        System.out.println("Completed ingesting " + type + ": " + resource.getFilename() + " with " + chunks.size() + " chunks.");
    }
}
