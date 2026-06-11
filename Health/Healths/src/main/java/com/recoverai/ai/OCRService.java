package com.recoverai.ai;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Service
public class OCRService {
    
    @Value("${ai.ocr.tesseract-path:/usr/bin/tesseract}")
    private String tesseractPath;
    
    private final Tesseract tesseract;
    
    public OCRService() {
        this.tesseract = new Tesseract();
        // tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata");
    }
    
    /**
     * Extract text from an image file
     */
    public String extractTextFromImage(String imagePath) {
        try {
            File imageFile = new File(imagePath);
            String text = tesseract.doOCR(imageFile);
            return cleanExtractedText(text);
        } catch (TesseractException e) {
            System.err.println("OCR failed for image: " + e.getMessage());
            return "OCR extraction failed: " + e.getMessage();
        }
    }
    
    /**
     * Extract text from a PDF file
     */
    public String extractTextFromPDF(String pdfPath) {
        StringBuilder extractedText = new StringBuilder();
        
        try (PDDocument document = Loader.loadPDF(new File(pdfPath))) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            
            // Convert each page to image and perform OCR
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300);
                
                try {
                    String pageText = tesseract.doOCR(bufferedImage);
                    extractedText.append("--- Page ").append(page + 1).append(" ---\n");
                    extractedText.append(pageText).append("\n\n");
                } catch (TesseractException e) {
                    extractedText.append("OCR failed for page ").append(page + 1).append("\n");
                }
            }
            
            return cleanExtractedText(extractedText.toString());
            
        } catch (IOException e) {
            System.err.println("PDF processing failed: " + e.getMessage());
            return "PDF processing failed: " + e.getMessage();
        }
    }
    
    /**
     * Extract text from various file types
     */
    public String extractText(String filePath) {
        String extension = getFileExtension(filePath).toLowerCase();
        
        switch (extension) {
            case "pdf":
                return extractTextFromPDF(filePath);
            case "jpg":
            case "jpeg":
            case "png":
            case "tiff":
            case "bmp":
                return extractTextFromImage(filePath);
            default:
                return "Unsupported file format: " + extension;
        }
    }
    
    /**
     * Clean and normalize extracted text
     */
    private String cleanExtractedText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        
        return text
                .replaceAll("\\s+", " ")  // Normalize whitespace
                .replaceAll("(?m)^\\s+", "")  // Remove leading whitespace
                .trim();
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
    }
    
    /**
     * Check if OCR is available
     */
    public boolean isOCRAvailable() {
        try {
            // Create a small test image
            BufferedImage testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            tesseract.doOCR(testImage);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
