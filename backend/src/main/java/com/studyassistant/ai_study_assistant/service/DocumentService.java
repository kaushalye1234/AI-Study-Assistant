package com.studyassistant.ai_study_assistant.service;

import com.studyassistant.ai_study_assistant.entity.Document;
import com.studyassistant.ai_study_assistant.repository.DocumentRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ChatService chatService;

    public DocumentService(DocumentRepository documentRepository, ChatService chatService) {
        this.documentRepository = documentRepository;
        this.chatService = chatService;
    }

    public Document uploadAndSummarize(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String fileType = getFileExtension(fileName);

        String extractedText = extractText(file, fileType);

        String prompt = "Summarize the following study material in a clear, concise way for a student. "
                + "Highlight key concepts and important points:\n\n" + extractedText;

        String summary = chatService.getAiResponse(prompt);

        Document document = new Document(fileName, fileType, extractedText, summary);
        return documentRepository.save(document);
    }

    private String extractText(MultipartFile file, String fileType) throws IOException {
        if (fileType.equalsIgnoreCase("pdf")) {
            return extractTextFromPdf(file);
        } else if (fileType.equalsIgnoreCase("docx")) {
            return extractTextFromDocx(file);
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + fileType);
        }
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractTextFromDocx(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {
            XWPFWordExtractor extractor = new XWPFWordExtractor(document);
            return extractor.getText();
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}