package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Disease;
import com.cropscience.entity.Pest;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfExportService {
    
    private static volatile PdfFont CHINESE_FONT;
    private static final Object FONT_LOCK = new Object();
    
    public byte[] exportCropToPdf(Crop crop) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {
            
            PdfFont font = getChineseFont();
            
            Paragraph title = new Paragraph(crop.getName())
                    .setFont(font)
                    .setFontSize(24)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            if (crop.getScientificName() != null) {
                Paragraph scientificName = new Paragraph("学名: " + crop.getScientificName())
                        .setFont(font)
                        .setFontSize(12)
                        .setItalic()
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(15);
                document.add(scientificName);
            }
            
            document.add(new Paragraph("【基本信息】")
                    .setFont(font)
                    .setFontSize(16)
                    .setBold()
                    .setMarginTop(10)
                    .setMarginBottom(5));
            
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{30, 70}))
                    .useAllAvailableWidth();
            
            addTableRow(infoTable, "科属", (crop.getFamily() != null ? crop.getFamily() : "") + 
                    (crop.getGenus() != null ? " " + crop.getGenus() : ""), font);
            addTableRow(infoTable, "生长周期", crop.getGrowthCycle() != null ? crop.getGrowthCycle() : "未知", font);
            addTableRow(infoTable, "生长天数", crop.getGrowthDays() != null ? crop.getGrowthDays() + "天" : "未知", font);
            addTableRow(infoTable, "主要分布", crop.getMainRegions() != null ? crop.getMainRegions() : "未知", font);
            addTableRow(infoTable, "适宜季节", crop.getSuitableSeasons() != null ? crop.getSuitableSeasons() : "未知", font);
            addTableRow(infoTable, "主要用途", crop.getUses() != null ? crop.getUses() : "未知", font);
            
            document.add(infoTable);
            
            if (crop.getIntroduction() != null && !crop.getIntroduction().isEmpty()) {
                document.add(new Paragraph("【作物介绍】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(crop.getIntroduction())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (crop.getNutritionalValue() != null && !crop.getNutritionalValue().isEmpty()) {
                document.add(new Paragraph("【营养价值】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(crop.getNutritionalValue())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
        }
        
        return baos.toByteArray();
    }
    
    public byte[] exportDiseaseToPdf(Disease disease) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {
            
            PdfFont font = getChineseFont();
            
            Paragraph title = new Paragraph(disease.getName())
                    .setFont(font)
                    .setFontSize(24)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            if (disease.getCrop() != null) {
                Paragraph cropName = new Paragraph("所属作物: " + disease.getCrop().getName())
                        .setFont(font)
                        .setFontSize(12)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(15);
                document.add(cropName);
            }
            
            if (disease.getAlias() != null) {
                document.add(new Paragraph("别名: " + disease.getAlias())
                        .setFont(font)
                        .setFontSize(12)
                        .setItalic()
                        .setMarginBottom(10));
            }
            
            if (disease.getSymptoms() != null && !disease.getSymptoms().isEmpty()) {
                document.add(new Paragraph("【症状表现】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(10)
                        .setMarginBottom(5));
                document.add(new Paragraph(disease.getSymptoms())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (disease.getPathogen() != null && !disease.getPathogen().isEmpty()) {
                document.add(new Paragraph("【病原】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(disease.getPathogen())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (disease.getOccurrencePattern() != null && !disease.getOccurrencePattern().isEmpty()) {
                document.add(new Paragraph("【发病规律】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(disease.getOccurrencePattern())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (disease.getPreventionMethods() != null && !disease.getPreventionMethods().isEmpty()) {
                document.add(new Paragraph("【预防方法】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(disease.getPreventionMethods())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (disease.getGreenControlMethods() != null && !disease.getGreenControlMethods().isEmpty()) {
                document.add(new Paragraph("【绿色防控方法】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(disease.getGreenControlMethods())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
        }
        
        return baos.toByteArray();
    }
    
    public byte[] exportPestToPdf(Pest pest) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {
            
            PdfFont font = getChineseFont();
            
            Paragraph title = new Paragraph(pest.getName())
                    .setFont(font)
                    .setFontSize(24)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            if (pest.getCrop() != null) {
                Paragraph cropName = new Paragraph("危害作物: " + pest.getCrop().getName())
                        .setFont(font)
                        .setFontSize(12)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(15);
                document.add(cropName);
            }
            
            if (pest.getAlias() != null || pest.getScientificName() != null) {
                StringBuilder sb = new StringBuilder();
                if (pest.getAlias() != null) sb.append("别名: ").append(pest.getAlias());
                if (pest.getScientificName() != null) {
                    if (sb.length() > 0) sb.append("  ");
                    sb.append("学名: ").append(pest.getScientificName());
                }
                if (sb.length() > 0) {
                    document.add(new Paragraph(sb.toString())
                            .setFont(font)
                            .setFontSize(12)
                            .setItalic()
                            .setMarginBottom(10));
                }
            }
            
            if (pest.getAppearance() != null && !pest.getAppearance().isEmpty()) {
                document.add(new Paragraph("【形态特征】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(10)
                        .setMarginBottom(5));
                document.add(new Paragraph(pest.getAppearance())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (pest.getSymptoms() != null && !pest.getSymptoms().isEmpty()) {
                document.add(new Paragraph("【危害症状】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(pest.getSymptoms())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (pest.getOccurrencePattern() != null && !pest.getOccurrencePattern().isEmpty()) {
                document.add(new Paragraph("【发生规律】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(pest.getOccurrencePattern())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (pest.getPreventionMethods() != null && !pest.getPreventionMethods().isEmpty()) {
                document.add(new Paragraph("【预防方法】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(pest.getPreventionMethods())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
            
            if (pest.getGreenControlMethods() != null && !pest.getGreenControlMethods().isEmpty()) {
                document.add(new Paragraph("【绿色防控方法】")
                        .setFont(font)
                        .setFontSize(16)
                        .setBold()
                        .setMarginTop(20)
                        .setMarginBottom(5));
                document.add(new Paragraph(pest.getGreenControlMethods())
                        .setFont(font)
                        .setFontSize(12)
                        .setFirstLineIndent(24)
                        .setMultipliedLeading(1.5f));
            }
        }
        
        return baos.toByteArray();
    }
    
    private PdfFont getChineseFont() throws IOException {
        if (CHINESE_FONT == null) {
            synchronized (FONT_LOCK) {
                if (CHINESE_FONT == null) {
                    try {
                        CHINESE_FONT = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H", true);
                    } catch (Exception e) {
                        CHINESE_FONT = PdfFontFactory.createFont();
                    }
                }
            }
        }
        return CHINESE_FONT;
    }
    
    private void addTableRow(Table table, String key, String value, PdfFont font) {
        table.addCell(new Paragraph(key).setFont(font).setFontSize(12).setBold());
        table.addCell(new Paragraph(value).setFont(font).setFontSize(12));
    }
}
