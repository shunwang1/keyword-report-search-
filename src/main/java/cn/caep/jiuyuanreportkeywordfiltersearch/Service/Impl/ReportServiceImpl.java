package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ReportCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Report;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.ReportKeywordRel;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.DocumentMappers.ReportMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.KeywordMappers.KeywordMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.KeywordTrieService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.ReportService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.DocumentPdfConverter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {


    @Resource
    private ReportMapper reportMapper;

    @Resource
    private KeywordTrieService keywordTrieService;

    @Resource
    private KeywordMapper keywordMapper;

    @Resource
    private DocumentPdfConverter documentPdfConverter;

    @Value("${file.upload-path}")
    private String localStorePath;

    @Override
    public Long uploadReport(Report report, MultipartFile file) {
        File storedFile = new File(report.getFilePath());
        try {
            file.transferTo(storedFile);
            populateStoredFileInfo(report, storedFile);
        } catch (Exception e) {
            throw new BusinessException(ResponseCode.FAILURE, "文件上传失败");
        }
        int affected = reportMapper.storeReport(report);
        if (affected == 0 || report.getID() == null) {
            throw new BusinessException(ResponseCode.FAILURE, "文件上传失败");
        }
        return report.getID();
    }

    @Override
    public boolean existsByFileName(String fileName) {
        return reportMapper.countByFileName(fileName) > 0;
    }

    @Override
    public List<Report> findByCategoryAndKeywords(Long category,
                                                  List<String> keywords,
                                                  String componentCategory,
                                                  String manufacturerName,
                                                  String modelSpec,
                                                  String batchNumber,
                                                  Integer offset,
                                                  Integer pageSize) {
        return reportMapper.findByCategoryAndKeywords(
                category, keywords, componentCategory, manufacturerName, modelSpec, batchNumber,
                offset, pageSize
        );
    }

    @Override
    public long countByCategoryAndKeywords(Long category,
                                           List<String> keywords,
                                           String componentCategory,
                                           String manufacturerName,
                                           String modelSpec,
                                           String batchNumber) {
        return reportMapper.countByCategoryAndKeywords(
                category, keywords, componentCategory, manufacturerName, modelSpec, batchNumber
        );
    }

    @Override
    public List<String> findDistinctManufacturersByCategory(Long category) {
        return reportMapper.findDistinctManufacturersByCategory(category);
    }

    @Override
    public List<Report> findByStatus(Integer status) {
        validateStatus(status);
        return reportMapper.findByStatus(status);
    }

    @Override
    public Report findById(Long reportId) {
        return reportMapper.findById(reportId);
    }

    @Override
    public List<String> findKeywordsByReportId(Long reportId) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }
        return keywordMapper.findKeywordsByReportId(reportId);
    }

    @Override
    public String ensurePreviewPdfPath(Long reportId) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }

        if (report.getFileType() != null && report.getFileType() == 1) {
            return resolveStoredFilePath(report);
        }

        String existingPdfPath = report.getFilePathPdf();
        if (existingPdfPath != null && !existingPdfPath.isBlank() && Files.exists(Path.of(existingPdfPath))) {
            return existingPdfPath;
        }

        if (report.getFileType() == null || report.getFileType() != 2) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "当前文件类型不支持预览");
        }

        String sourcePath = resolveStoredFilePath(report);
        if (sourcePath == null || sourcePath.isBlank() || !Files.exists(Path.of(sourcePath))) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "原始文件不存在");
        }

        try {
            String generatedPdfPath = documentPdfConverter.convertWordToPdf(new File(sourcePath));
            reportMapper.updateFilePathPdfById(reportId, generatedPdfPath);
            return generatedPdfPath;
        } catch (BusinessException e) {
            log.warn("preview pdf generation failed, reportId={}, filePath={}", reportId, sourcePath, e);
            throw new BusinessException(ResponseCode.FAILURE, "PDF预览生成失败，请下载原文件");
        }
    }

    @Override
    @Transactional
    public void deleteReportById(Long reportId) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }

        reportMapper.deleteRelationsByReportId(reportId);
        int affected = reportMapper.deleteReportById(reportId);
        if (affected == 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }

        String filePath = resolveStoredFilePath(report);
        if (filePath != null && !filePath.isBlank()) {
            try {
                Files.deleteIfExists(Path.of(filePath));
            } catch (IOException e) {
                throw new BusinessException(ResponseCode.FAILURE, "本地文件删除失败");
            }
        }
        String pdfPath = report.getFilePathPdf();
        if (pdfPath != null && !pdfPath.isBlank() && !pdfPath.equals(filePath)) {
            try {
                Files.deleteIfExists(Path.of(pdfPath));
            } catch (IOException e) {
                throw new BusinessException(ResponseCode.FAILURE, "PDF预览文件删除失败");
            }
        }
    }

    @Override
    public void updateStatusById(Long reportId, Integer status) {
        validateStatus(status);
        int affected = reportMapper.updateStatusById(reportId, status);
        if (affected == 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }
    }

    @Override
    public List<String> matchAndSaveKeywords(Long reportId,
                                             Long category,
                                             String text,
                                             List<String> forceKeywords) {
        Map<String, Long> keywordIdMap =
                keywordTrieService.getKeywordIdMap(category);

        String normalizedText = normalizeForMatching(text);
        Set<String> matched = new HashSet<>();
        for (String keyword : keywordIdMap.keySet()) {
            if (isKeywordMatch(keyword, normalizedText)) {
                matched.add(keyword);
            }
        }

        if (forceKeywords != null && !forceKeywords.isEmpty()) {
            forceKeywords.stream()
                    .filter(value -> value != null && !value.isBlank())
                    .map(String::trim)
                    .forEach(matched::add);
        }

        List<ReportKeywordRel> relations = new ArrayList<>();
        Set<Long> keywordIds = new HashSet<>();

        for (String kw : matched) {
            Long keywordId = keywordIdMap.get(kw);
            if (keywordId == null || !keywordIds.add(keywordId)) {
                continue;
            }

            ReportKeywordRel rel = new ReportKeywordRel();
            rel.setReportId(reportId);
            rel.setKeywordId(keywordId);

            relations.add(rel);
        }

        if (!relations.isEmpty()) {
            keywordMapper.batchInsertRelation(relations);
        }

        return new ArrayList<>(matched);
    }

    private boolean isKeywordMatch(String keyword, String normalizedSource) {
        String normalizedKeyword = normalizeKeyword(keyword);
        if (normalizedKeyword.isBlank() || normalizedSource.isBlank()) {
            return false;
        }
        Pattern pattern = Pattern.compile(
                buildMatchPattern(normalizedKeyword, isCodeLikeKeyword(normalizedKeyword)),
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        );
        return pattern.matcher(normalizedSource).find();
    }

    private String buildMatchPattern(String normalizedKeyword, boolean codeLikeKeyword) {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < normalizedKeyword.length(); i++) {
            if (i > 0) {
                body.append("\\s*");
            }
            body.append(Pattern.quote(String.valueOf(normalizedKeyword.charAt(i))));
        }
        if (codeLikeKeyword) {
            return "(?<![\\p{L}\\p{N}])" + body + "(?![\\p{L}\\p{N}])";
        }
        return body.toString();
    }

    private String normalizeForMatching(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKC);
        normalized = normalized.replaceAll("[\\u200B-\\u200D\\uFEFF]", "");
        normalized = normalized.replaceAll("[‐‑‒–—―－]", "-");
        normalized = normalized.replace('\u00A0', ' ');
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    private String normalizeKeyword(String keyword) {
        return normalizeForMatching(keyword).replace(" ", "");
    }

    private boolean isCodeLikeKeyword(String normalizedKeyword) {
        boolean hasHan = normalizedKeyword.codePoints()
                .anyMatch(codePoint -> Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HAN);
        boolean hasAsciiLetterOrDigit = normalizedKeyword.chars()
                .anyMatch(ch -> Character.isDigit(ch) || (ch <= 127 && Character.isLetter(ch)));
        return !hasHan && hasAsciiLetterOrDigit;
    }

    private String resolveStoredFilePath(Report report) {
        if (report.getFilePath() != null && !report.getFilePath().isBlank()) {
            return report.getFilePath();
        }
        if (report.getFileName() != null && !report.getFileName().isBlank()) {
            return Paths.get(localStorePath, report.getFileName()).toString();
        }
        return null;
    }

    private void populateStoredFileInfo(Report report, File storedFile) {
        String lowerFileName = storedFile.getName().toLowerCase();
        if (lowerFileName.endsWith(".pdf")) {
            report.setFileType(1);
            report.setFilePathPdf(storedFile.getAbsolutePath());
            return;
        }
        if (lowerFileName.endsWith(".doc") || lowerFileName.endsWith(".docx")) {
            report.setFileType(2);
            try {
                report.setFilePathPdf(documentPdfConverter.convertWordToPdf(storedFile));
            } catch (BusinessException e) {
                log.warn("pdf generation skipped during upload, filePath={}", storedFile.getAbsolutePath(), e);
                report.setFilePathPdf(null);
            }
            return;
        }
        throw new BusinessException(ResponseCode.BAD_REQUEST, "仅支持pdf/doc/docx文件");
    }

    private void validateStatus(Integer status) {
        if (status == null
                || (status != ReportCode.PENDING
                && status != ReportCode.APPROVED
                && status != ReportCode.REJECTED)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "status不合法");
        }
    }

}
