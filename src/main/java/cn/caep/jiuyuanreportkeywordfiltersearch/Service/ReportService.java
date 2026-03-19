package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Report;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ReportService {

    Long uploadReport(Report report, MultipartFile file);

    boolean existsByFileName(String fileName);

    List<Report> findByCategoryAndKeywords(Long category,
                                           List<String> keywords,
                                           String componentCategory,
                                           String manufacturerName,
                                           String modelSpec,
                                           String batchNumber,
                                           Integer offset,
                                           Integer pageSize);
    long countByCategoryAndKeywords(Long category,
                                    List<String> keywords,
                                    String componentCategory,
                                    String manufacturerName,
                                    String modelSpec,
                                    String batchNumber);
    List<String> findDistinctManufacturersByCategory(Long category);
    List<Report> findByStatus(Integer status);

    Report findById(Long reportId);
    List<String> findKeywordsByReportId(Long reportId);
    String ensurePreviewPdfPath(Long reportId);
    void deleteReportById(Long reportId);
    void updateStatusById(Long reportId, Integer status);

    List<String> matchAndSaveKeywords(Long reportId,
                                      Long category,
                                      String text,
                                      List<String> forceKeywords);

}
