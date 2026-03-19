package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.DocumentMappers;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Report;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ReportMapper {

    @Insert("""
    INSERT INTO WEB_SEARCH_KEYWORD.REPORTS
    (FILE_NAME, FILE_PATH, CATEGORY, COMPONENT_CATEGORY, MANUFACTURER_NAME, MODEL_SPEC, BATCH_NUMBER,
     UPLOAD_DATE, STATUS, FILE_TYPE, FILE_PATH_PDF)
    VALUES
    (#{fileName}, #{filePath}, #{category}, #{componentCategory}, #{manufacturerName},
     #{modelSpec}, #{batchNumber}, #{uploadTime}, #{status}, #{fileType}, #{filePathPdf})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "ID")
    int storeReport(Report report);

    @Select("""
    SELECT COUNT(1)
    FROM WEB_SEARCH_KEYWORD.REPORTS
    WHERE FILE_NAME = #{fileName}
    """)
    int countByFileName(String fileName);

    @Select("""
    <script>
    SELECT
        r.ID AS ID,
        r.FILE_NAME AS fileName,
        r.FILE_PATH AS filePath,
        r.FILE_TYPE AS fileType,
        r.FILE_PATH_PDF AS filePathPdf,
        r.CATEGORY AS category,
        r.COMPONENT_CATEGORY AS componentCategory,
        r.MANUFACTURER_NAME AS manufacturerName,
        r.MODEL_SPEC AS modelSpec,
        r.BATCH_NUMBER AS batchNumber,
        r.UPLOAD_DATE AS uploadTime,
        r.STATUS AS status
    FROM WEB_SEARCH_KEYWORD.REPORTS r
    WHERE r.CATEGORY = #{category}
      <if test="keywords != null and keywords.size() > 0">
          AND EXISTS (
              SELECT 1
              FROM WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL rel
              JOIN WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY k ON k.ID = rel.KEYWORD_ID
              WHERE rel.REPORT_ID = r.ID
                AND k.KEYWORD IN
                <foreach collection="keywords" item="kw" open="(" separator="," close=")">
                    #{kw}
                </foreach>
          )
      </if>
      <if test="componentCategory != null and componentCategory != ''">
          AND r.COMPONENT_CATEGORY = #{componentCategory}
      </if>
      <if test="manufacturerName != null and manufacturerName != ''">
          AND r.MANUFACTURER_NAME = #{manufacturerName}
      </if>
      <if test="modelSpec != null and modelSpec != ''">
          AND r.MODEL_SPEC = #{modelSpec}
      </if>
      <if test="batchNumber != null and batchNumber != ''">
          AND r.BATCH_NUMBER = #{batchNumber}
      </if>
    ORDER BY r.ID DESC
    OFFSET #{offset} ROWS FETCH NEXT #{pageSize} ROWS ONLY
    </script>
    """)
    List<Report> findByCategoryAndKeywords(@Param("category") Long category,
                                           @Param("keywords") List<String> keywords,
                                           @Param("componentCategory") String componentCategory,
                                           @Param("manufacturerName") String manufacturerName,
                                           @Param("modelSpec") String modelSpec,
                                           @Param("batchNumber") String batchNumber,
                                           @Param("offset") Integer offset,
                                           @Param("pageSize") Integer pageSize);

    @Select("""
    <script>
    SELECT COUNT(1)
    FROM WEB_SEARCH_KEYWORD.REPORTS r
    WHERE r.CATEGORY = #{category}
      <if test="keywords != null and keywords.size() > 0">
          AND EXISTS (
              SELECT 1
              FROM WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL rel
              JOIN WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY k ON k.ID = rel.KEYWORD_ID
              WHERE rel.REPORT_ID = r.ID
                AND k.KEYWORD IN
                <foreach collection="keywords" item="kw" open="(" separator="," close=")">
                    #{kw}
                </foreach>
          )
      </if>
      <if test="componentCategory != null and componentCategory != ''">
          AND r.COMPONENT_CATEGORY = #{componentCategory}
      </if>
      <if test="manufacturerName != null and manufacturerName != ''">
          AND r.MANUFACTURER_NAME = #{manufacturerName}
      </if>
      <if test="modelSpec != null and modelSpec != ''">
          AND r.MODEL_SPEC = #{modelSpec}
      </if>
      <if test="batchNumber != null and batchNumber != ''">
          AND r.BATCH_NUMBER = #{batchNumber}
      </if>
    </script>
    """)
    long countByCategoryAndKeywords(@Param("category") Long category,
                                    @Param("keywords") List<String> keywords,
                                    @Param("componentCategory") String componentCategory,
                                    @Param("manufacturerName") String manufacturerName,
                                    @Param("modelSpec") String modelSpec,
                                    @Param("batchNumber") String batchNumber);

    @Select("""
    SELECT
        r.ID AS ID,
        r.FILE_NAME AS fileName,
        r.FILE_PATH AS filePath,
        r.FILE_TYPE AS fileType,
        r.FILE_PATH_PDF AS filePathPdf,
        r.CATEGORY AS category,
        r.COMPONENT_CATEGORY AS componentCategory,
        r.MANUFACTURER_NAME AS manufacturerName,
        r.MODEL_SPEC AS modelSpec,
        r.BATCH_NUMBER AS batchNumber,
        r.UPLOAD_DATE AS uploadTime,
        r.STATUS AS status
    FROM WEB_SEARCH_KEYWORD.REPORTS r
    WHERE r.ID = #{id}
    """)
    Report findById(Long id);

    @Delete("""
    DELETE FROM WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL
    WHERE REPORT_ID = #{reportId}
    """)
    int deleteRelationsByReportId(Long reportId);

    @Delete("""
    DELETE FROM WEB_SEARCH_KEYWORD.REPORTS
    WHERE ID = #{reportId}
    """)
    int deleteReportById(Long reportId);

    @Select("""
    SELECT
        r.ID AS ID,
        r.FILE_NAME AS fileName,
        r.FILE_PATH AS filePath,
        r.FILE_TYPE AS fileType,
        r.FILE_PATH_PDF AS filePathPdf,
        r.CATEGORY AS category,
        r.COMPONENT_CATEGORY AS componentCategory,
        r.MANUFACTURER_NAME AS manufacturerName,
        r.MODEL_SPEC AS modelSpec,
        r.BATCH_NUMBER AS batchNumber,
        r.UPLOAD_DATE AS uploadTime,
        r.STATUS AS status
    FROM WEB_SEARCH_KEYWORD.REPORTS r
    WHERE r.STATUS = #{status}
    ORDER BY r.ID DESC
    """)
    List<Report> findByStatus(Integer status);

    @Update("""
    UPDATE WEB_SEARCH_KEYWORD.REPORTS
    SET STATUS = #{status}
    WHERE ID = #{reportId}
    """)
    int updateStatusById(@Param("reportId") Long reportId, @Param("status") Integer status);

    @Update("""
    UPDATE WEB_SEARCH_KEYWORD.REPORTS
    SET FILE_PATH_PDF = #{filePathPdf}
    WHERE ID = #{reportId}
    """)
    int updateFilePathPdfById(@Param("reportId") Long reportId, @Param("filePathPdf") String filePathPdf);

    @Select("""
    SELECT DISTINCT r.MANUFACTURER_NAME
    FROM WEB_SEARCH_KEYWORD.REPORTS r
    WHERE r.CATEGORY = #{category}
      AND r.MANUFACTURER_NAME IS NOT NULL
      AND r.MANUFACTURER_NAME <> ''
    ORDER BY r.MANUFACTURER_NAME
    """)
    List<String> findDistinctManufacturersByCategory(Long category);

}
