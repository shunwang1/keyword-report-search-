package cn.caep.jiuyuanreportkeywordfiltersearch.Utils;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class FileExtractor {
    public String extractText(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "文件名不能为空");
        }
        String fileName = originalFilename.toLowerCase();

        try {
            if (fileName.endsWith(".pdf")) {
                return extractPdf(file);
            }
            if (fileName.endsWith(".docx")) {
                return extractDocx(file);
            }
            if (fileName.endsWith(".doc")) {
                return extractDoc(file);
            }
            throw new BusinessException(ResponseCode.BAD_REQUEST, "不支持的文件类型");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResponseCode.FAILURE, "文件文字提取失败");
        }
    }

    private String extractPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocx(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            XWPFWordExtractor extractor = new XWPFWordExtractor(document);
            return extractor.getText();
        }
    }

    private String extractDoc(MultipartFile file) throws IOException {
        try (HWPFDocument document = new HWPFDocument(file.getInputStream())) {
            WordExtractor extractor = new WordExtractor(document);
            return extractor.getText();
        }
    }
}
