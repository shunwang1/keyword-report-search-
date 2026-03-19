package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.MetadataMappers;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MetadataMapper {

    @Select("""
        SELECT COMPONENT_CATEGORY
        FROM WEB_SEARCH_KEYWORD.COMPONENT_CATEGORY_TABLE
        WHERE CATEGORY_ID = #{categoryId}
        ORDER BY COMPONENT_CATEGORY
    """)
    List<String> findComponentCategoriesByCategoryId(@Param("categoryId") Long categoryId);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.COMPONENT_CATEGORY_TABLE
        WHERE CATEGORY_ID = #{categoryId}
          AND COMPONENT_CATEGORY = #{value}
    """)
    int countComponentCategory(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.COMPONENT_CATEGORY_TABLE (COMPONENT_CATEGORY, CATEGORY_ID)
        VALUES (#{value}, #{categoryId})
    """)
    int insertComponentCategory(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.COMPONENT_CATEGORY_TABLE
        WHERE CATEGORY_ID = #{categoryId}
          AND COMPONENT_CATEGORY = #{value}
    """)
    int deleteComponentCategory(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Select("""
        SELECT MANUFACTURER_NAME
        FROM WEB_SEARCH_KEYWORD.MANUFACTURER_TABLE
        WHERE CATEGORY = #{categoryId}
        ORDER BY MANUFACTURER_NAME
    """)
    List<String> findManufacturersByCategoryId(@Param("categoryId") Long categoryId);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.MANUFACTURER_TABLE
        WHERE CATEGORY = #{categoryId}
          AND MANUFACTURER_NAME = #{value}
    """)
    int countManufacturer(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.MANUFACTURER_TABLE (MANUFACTURER_NAME, CATEGORY)
        VALUES (#{value}, #{categoryId})
    """)
    int insertManufacturer(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.MANUFACTURER_TABLE
        WHERE CATEGORY = #{categoryId}
          AND MANUFACTURER_NAME = #{value}
    """)
    int deleteManufacturer(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Select("""
        SELECT MODEL_SPEC
        FROM WEB_SEARCH_KEYWORD.MODEL_SPEC_TABLE
        WHERE CATEGORY_ID = #{categoryId}
        ORDER BY MODEL_SPEC
    """)
    List<String> findModelSpecsByCategoryId(@Param("categoryId") Long categoryId);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.MODEL_SPEC_TABLE
        WHERE CATEGORY_ID = #{categoryId}
          AND MODEL_SPEC = #{value}
    """)
    int countModelSpec(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.MODEL_SPEC_TABLE (MODEL_SPEC, CATEGORY_ID)
        VALUES (#{value}, #{categoryId})
    """)
    int insertModelSpec(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.MODEL_SPEC_TABLE
        WHERE CATEGORY_ID = #{categoryId}
          AND MODEL_SPEC = #{value}
    """)
    int deleteModelSpec(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Select("""
        SELECT BATCH_NUMBER
        FROM WEB_SEARCH_KEYWORD.BATCH_NUMBER_TABLE
        WHERE CATEGORY = #{categoryId}
        ORDER BY BATCH_NUMBER
    """)
    List<String> findBatchNumbersByCategoryId(@Param("categoryId") Long categoryId);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.BATCH_NUMBER_TABLE
        WHERE CATEGORY = #{categoryId}
          AND BATCH_NUMBER = #{value}
    """)
    int countBatchNumber(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.BATCH_NUMBER_TABLE (BATCH_NUMBER, CATEGORY)
        VALUES (#{value}, #{categoryId})
    """)
    int insertBatchNumber(@Param("categoryId") Long categoryId, @Param("value") String value);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.BATCH_NUMBER_TABLE
        WHERE CATEGORY = #{categoryId}
          AND BATCH_NUMBER = #{value}
    """)
    int deleteBatchNumber(@Param("categoryId") Long categoryId, @Param("value") String value);
}
