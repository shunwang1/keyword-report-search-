package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Metadata.CategoryInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.CategoryMappers.CategoryMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.CategoryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    @Override
    public List<CategoryInfo> findAllCategories() {
        try {
            return categoryMapper.findAllCategories();
        } catch (Exception e) {
            log.error("query categories failed", e);
            throw new BusinessException(ResponseCode.FAILURE, "类别查询失败");
        }
    }

    @Override
    public void addCategory(String category) {
        try {
            if (categoryMapper.countByCategory(category) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "类别已存在");
            }
            categoryMapper.insertCategory(category);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add category failed, category={}", category, e);
            throw new BusinessException(ResponseCode.FAILURE, "类别新增失败");
        }
    }

    @Override
    public void deleteCategory(String category) {
        try {
            int affected = categoryMapper.deleteByCategory(category);
            if (affected == 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, "类别不存在");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("delete category failed, category={}", category, e);
            throw new BusinessException(ResponseCode.FAILURE, "类别删除失败");
        }
    }
}
