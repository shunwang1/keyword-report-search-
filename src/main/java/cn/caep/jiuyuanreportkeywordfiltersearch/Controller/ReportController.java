package cn.caep.jiuyuanreportkeywordfiltersearch.Controller;

import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ReportCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Report;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.ReportService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.FileExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Value("${file.upload-path}")
    private String localStorePath;

    @Autowired
    private FileExtractor fileExtractor;

    @PostMapping(value = {"/upload", "/reports/upload", "/reports/upl1oad"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") Long category,
            @RequestParam("modelSpec") String modelSpec,
            @RequestParam("componentCategory") String componentCategory,
            @RequestParam(value = "manufacturerName", required = false) String manufacturerName,
            @RequestParam(value = "batchNumber", required = false) String batchNumber
    ) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "上传文件不能为空");
        }
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        if (modelSpec == null || modelSpec.isBlank()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "modelSpec不能为空");
        }
        if (componentCategory == null || componentCategory.isBlank()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "componentCategory不能为空");
        }

        File dir = new File(localStorePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "文件名格式不正确");
        }
        String safeFileName = Paths.get(originalName).getFileName().toString();
        if (reportService.existsByFileName(safeFileName)) {
            throw new BusinessException(ResponseCode.CONFLICT, "文件名重复，请重命名后再上传");
        }
        String fullStorePath = localStorePath + File.separator + safeFileName;


        Report report = new Report();
        report.setFileName(safeFileName);
        report.setFilePath(fullStorePath);
        report.setCategory(category);
        report.setModelSpec(modelSpec.trim());
        report.setComponentCategory(componentCategory.trim());
        report.setManufacturerName(normalizeOptional(manufacturerName));
        report.setBatchNumber(normalizeOptional(batchNumber));
        report.setStatus(ReportCode.PENDING);
        report.setUploadTime(new java.util.Date());

        String fileContext = fileExtractor.extractText(file);
        System.out.println(fileContext);
        Long response = reportService.uploadReport(report, file);
        reportService.matchAndSaveKeywords(
                response,
                category,
                buildMatchSource(fileContext, safeFileName, batchNumber),
                buildForceKeywords(report)
        );
        return Result.success(ResponseCode.SUCCESS,"上传成功",null);
    }

    @PostMapping(value = "/reports/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result searchReports(
            @RequestParam("category") Long category,
            @RequestParam(value = "keyword", required = false) List<String> keywords,
            @RequestParam(value = "componentCategory", required = false) String componentCategory,
            @RequestParam(value = "manufacturerName", required = false) String manufacturerName,
            @RequestParam(value = "manufacturer", required = false) String legacyManufacturer,
            @RequestParam(value = "manufacture", required = false) String legacyManufacture,
            @RequestParam(value = "modelSpec", required = false) String modelSpec,
            @RequestParam(value = "batchNumber", required = false) String batchNumber,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "15") Integer pageSize
    ) {
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        if (page == null || page < 1) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "page必须大于等于1");
        }
        if (pageSize == null || pageSize < 1) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "pageSize必须大于等于1");
        }
        int normalizedPageSize = Math.min(pageSize, 15);
        int offset = (page - 1) * normalizedPageSize;
        List<String> normalizedKeywords = normalizeKeywords(keywords);
        String normalizedManufacturer = firstNonBlank(manufacturerName, legacyManufacturer, legacyManufacture);

        List<Report> reports = reportService.findByCategoryAndKeywords(
                category,
                normalizedKeywords,
                normalizeOptional(componentCategory),
                normalizedManufacturer,
                normalizeOptional(modelSpec),
                normalizeOptional(batchNumber),
                offset,
                normalizedPageSize
        );
        long total = reportService.countByCategoryAndKeywords(
                category,
                normalizedKeywords,
                normalizeOptional(componentCategory),
                normalizedManufacturer,
                normalizeOptional(modelSpec),
                normalizeOptional(batchNumber)
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("page", page);
        payload.put("pageSize", normalizedPageSize);
        payload.put("total", total);
        payload.put("records", reports);

        return Result.success(ResponseCode.SUCCESS, "查询成功", payload, null);
    }

    @GetMapping(value = "/reports/status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result searchReportsByStatus(@RequestParam("status") Integer status) {
        List<Report> reports = reportService.findByStatus(status);
        return Result.success(ResponseCode.SUCCESS, "查询成功", reports, null);
    }

    @GetMapping(value = "/reports/file")
    public ResponseEntity<Resource> downloadReportFile(@RequestParam("id") Long reportId) {
        if (reportId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }

        Report report = reportService.findById(reportId);
        if (report == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }

        File file = new File(report.getFilePath());
        if (!file.exists() || !file.isFile()) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "文件不存在");
        }

        return buildFileResponse(new FileSystemResource(file), report.getFileName(), resolveMediaType(report.getFileName()), false);
    }

    @GetMapping(value = "/reports/preview")
    public ResponseEntity<Resource> previewReportFile(@RequestParam("id") Long reportId) {
        if (reportId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }

        Report report = reportService.findById(reportId);
        if (report == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "报告不存在");
        }
        String pdfPath = reportService.ensurePreviewPdfPath(reportId);
        File pdfFile = new File(pdfPath);
        if (!pdfFile.exists() || !pdfFile.isFile()) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "PDF预览文件不存在");
        }

        String previewFileName = replaceExtension(report.getFileName(), ".pdf");
        return buildFileResponse(new FileSystemResource(pdfFile), previewFileName, MediaType.APPLICATION_PDF, true);
    }

    @GetMapping(value = "/reports/{id}/keywords", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryReportKeywords(@PathVariable("id") Long reportId) {
        if (reportId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }
        return Result.success(
                ResponseCode.SUCCESS,
                "查询成功",
                reportService.findKeywordsByReportId(reportId),
                null
        );
    }

    @DeleteMapping(value = "/reports/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteReport(@PathVariable("id") Long reportId) {
        if (reportId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }

        reportService.deleteReportById(reportId);
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    @PatchMapping(value = "/reports/{id}/status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result updateReportStatus(@PathVariable("id") Long reportId,
                                     @RequestParam("status") Integer status) {
        if (reportId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }
        reportService.updateStatusById(reportId, status);
        return Result.success(ResponseCode.SUCCESS, "状态更新成功", null);
    }

    private List<String> buildForceKeywords(Report report) {
        List<String> values = new ArrayList<>();
        values.add(report.getComponentCategory());
        values.add(report.getManufacturerName());
        values.add(report.getModelSpec());
        values.add(report.getBatchNumber());
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }

    private String buildMatchSource(String fileContext, String fileName, String batchNo) {
        StringBuilder builder = new StringBuilder();
        if (fileContext != null) {
            builder.append(fileContext);
        }
        if (fileName != null && !fileName.isBlank()) {
            builder.append('\n').append(fileName);
        }
        String normalizedBatchNo = normalizeOptional(batchNo);
        if (normalizedBatchNo != null) {
            builder.append('\n').append(normalizedBatchNo);
        }
        return builder.toString();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String firstNonBlank(String... values) {
        return Arrays.stream(values)
                .map(this::normalizeOptional)
                .filter(value -> value != null)
                .findFirst()
                .orElse(null);
    }

    private List<String> normalizeKeywords(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return null;
        }
        List<String> normalized = keywords.stream()
                .map(this::normalizeOptional)
                .filter(value -> value != null)
                .distinct()
                .toList();
        return normalized.isEmpty() ? null : normalized;
    }

    private MediaType resolveMediaType(String fileName) {
        return MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
    }

    private String buildAsciiFallbackFileName(String fileName) {
        String sanitized = fileName.replaceAll("[^\\x20-\\x7E]", "_");
        return sanitized.isBlank() ? "download" : sanitized;
    }

    private String replaceExtension(String fileName, String newExtension) {
        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return fileName + newExtension;
        }
        return fileName.substring(0, index) + newExtension;
    }

    private ResponseEntity<Resource> buildFileResponse(Resource resource,
                                                       String fileName,
                                                       MediaType mediaType,
                                                       boolean inline) {
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        String asciiFallbackFileName = buildAsciiFallbackFileName(fileName);
        String dispositionType = inline ? "inline" : "attachment";
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        dispositionType + "; filename=\"" + asciiFallbackFileName + "\"; filename*=UTF-8''" + encodedFileName)
                .body(resource);
    }
}
