package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Metadata.CategoryInfo;

import java.util.List;

public interface CategoryService {

    List<CategoryInfo> findAllCategories();

    void addCategory(String category);

    void deleteCategory(String category);
}
