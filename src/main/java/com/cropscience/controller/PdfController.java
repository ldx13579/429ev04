package com.cropscience.controller;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Disease;
import com.cropscience.entity.Pest;
import com.cropscience.service.CropService;
import com.cropscience.service.DiseaseService;
import com.cropscience.service.PdfExportService;
import com.cropscience.service.PestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/pdf")
@RequiredArgsConstructor
public class PdfController {
    
    private final PdfExportService pdfExportService;
    private final CropService cropService;
    private final DiseaseService diseaseService;
    private final PestService pestService;
    
    @GetMapping("/crop/{id}")
    public ResponseEntity<byte[]> exportCropPdf(@PathVariable Long id) throws IOException {
        Crop crop = cropService.getCropById(id)
                .orElseThrow(() -> new IllegalArgumentException("作物不存在: " + id));
        
        byte[] pdfBytes = pdfExportService.exportCropToPdf(crop);
        
        String filename = URLEncoder.encode(crop.getName() + "介绍.pdf", StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
    
    @GetMapping("/disease/{id}")
    public ResponseEntity<byte[]> exportDiseasePdf(@PathVariable Long id) throws IOException {
        Disease disease = diseaseService.getDiseaseById(id)
                .orElseThrow(() -> new IllegalArgumentException("病害不存在: " + id));
        
        byte[] pdfBytes = pdfExportService.exportDiseaseToPdf(disease);
        
        String filename = URLEncoder.encode(disease.getName() + "防治指南.pdf", StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
    
    @GetMapping("/pest/{id}")
    public ResponseEntity<byte[]> exportPestPdf(@PathVariable Long id) throws IOException {
        Pest pest = pestService.getPestById(id)
                .orElseThrow(() -> new IllegalArgumentException("虫害不存在: " + id));
        
        byte[] pdfBytes = pdfExportService.exportPestToPdf(pest);
        
        String filename = URLEncoder.encode(pest.getName() + "防治指南.pdf", StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
