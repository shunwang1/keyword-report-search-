package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.KeywordMappers;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Keyword;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.ReportKeywordRel;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface KeywordMapper {

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY (KEYWORD, CATEGORY)
        VALUES (#{keyword}, #{category})
    """)
    void insertKeyword(Keyword keyword);

    @Select("""
    SELECT ID, KEYWORD
    FROM WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY
    WHERE CATEGORY = #{category}
    """)
    List<Keyword> findByCategory(Long category);

    @Select("""
    SELECT k.KEYWORD
    FROM WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL rel
    JOIN WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY k ON k.ID = rel.KEYWORD_ID
    WHERE rel.REPORT_ID = #{reportId}
    ORDER BY k.KEYWORD
    """)
    List<String> findKeywordsByReportId(@Param("reportId") Long reportId);

    @Insert("""
    <script>
    INSERT INTO WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL(REPORT_ID, KEYWORD_ID)
    VALUES
    <foreach collection="list" item="item" separator=",">
    (#{item.reportId}, #{item.keywordId})
    </foreach>
    </script>
    """)
    int batchInsertRelation(List<ReportKeywordRel> list);

    @Delete("""
    DELETE FROM WEB_SEARCH_KEYWORD.REPORT_KEYWORD_REL
    WHERE KEYWORD_ID IN (
        SELECT ID
        FROM WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY
        WHERE CATEGORY = #{category}
          AND KEYWORD = #{keyword}
    )
    """)
    int deleteRelationsByKeywordAndCategory(@Param("keyword") String keyword,
                                            @Param("category") Long category);

    @Delete("""
    DELETE FROM WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY
    WHERE CATEGORY = #{category}
      AND KEYWORD = #{keyword}
    """)
    int deleteKeywordByCategoryAndKeyword(@Param("keyword") String keyword,
                                          @Param("category") Long category);

    @Update("""
    UPDATE WEB_SEARCH_KEYWORD.KEYWORD_DICTIONARY
    SET KEYWORD = #{newKeyword}
    WHERE CATEGORY = #{category}
      AND KEYWORD = #{oldKeyword}
    """)
    int updateKeywordByCategoryAndKeyword(@Param("category") Long category,
                                          @Param("oldKeyword") String oldKeyword,
                                          @Param("newKeyword") String newKeyword);

}
