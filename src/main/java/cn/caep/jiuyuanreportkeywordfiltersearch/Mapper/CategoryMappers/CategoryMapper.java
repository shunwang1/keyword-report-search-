package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.CategoryMappers;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Metadata.CategoryInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("""
        SELECT ID, CATEGORY
        FROM WEB_SEARCH_KEYWORD.CATEGORY_TABLE
        ORDER BY CATEGORY
    """)
    List<CategoryInfo> findAllCategories();

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.CATEGORY_TABLE
        WHERE CATEGORY = #{category}
    """)
    int countByCategory(@Param("category") String category);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.CATEGORY_TABLE (CATEGORY)
        VALUES (#{category})
    """)
    int insertCategory(@Param("category") String category);

    @Select("""
        SELECT ID, CATEGORY
        FROM WEB_SEARCH_KEYWORD.CATEGORY_TABLE
        WHERE CATEGORY = #{category}
    """)
    CategoryInfo findByCategory(@Param("category") String category);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.CATEGORY_TABLE
        WHERE ID = #{id}
    """)
    int countById(@Param("id") Long id);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.CATEGORY_TABLE
        WHERE CATEGORY = #{category}
    """)
    int deleteByCategory(@Param("category") String category);
}
