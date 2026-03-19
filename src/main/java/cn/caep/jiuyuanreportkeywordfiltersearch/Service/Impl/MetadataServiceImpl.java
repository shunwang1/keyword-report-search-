package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.CategoryMappers.CategoryMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.MetadataMappers.MetadataMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.MetadataService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class MetadataServiceImpl implements MetadataService {

    @Resource
    private MetadataMapper metadataMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Override
    public List<String> findComponentCategories(Long categoryId) {
        validateCategoryId(categoryId);
        try {
            return metadataMapper.findComponentCategoriesByCategoryId(categoryId);
        } catch (Exception e) {
            log.error("query component categories failed, categoryId={}", categoryId, e);
            throw new BusinessException(ResponseCode.FAILURE, "元器件门类查询失败");
        }
    }

    @Override
    public void addComponentCategory(Long categoryId, String value) {
        validateCategoryId(categoryId);
        try {
            if (metadataMapper.countComponentCategory(categoryId, value) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "元器件门类已存在");
            }
            metadataMapper.insertComponentCategory(categoryId, value);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add component category failed, categoryId={}, value={}", categoryId, value, e);
            throw new BusinessException(ResponseCode.FAILURE, "元器件门类新增失败");
        }
    }

    @Override
    public void deleteComponentCategory(Long categoryId, String value) {
        validateCategoryId(categoryId);
        deleteValue(
                () -> metadataMapper.deleteComponentCategory(categoryId, value),
                "元器件门类不存在",
                "元器件门类删除失败",
                "delete component category failed, categoryId={}, value={}",
                categoryId,
                value
        );
    }

    @Override
    public List<String> findManufacturers(Long categoryId) {
        validateCategoryId(categoryId);
        try {
            return metadataMapper.findManufacturersByCategoryId(categoryId);
        } catch (Exception e) {
            log.error("query manufacturers failed, categoryId={}", categoryId, e);
            throw new BusinessException(ResponseCode.FAILURE, "厂家查询失败");
        }
    }

    @Override
    public void addManufacturer(Long categoryId, String value) {
        validateCategoryId(categoryId);
        try {
            if (metadataMapper.countManufacturer(categoryId, value) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "厂家已存在");
            }
            metadataMapper.insertManufacturer(categoryId, value);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add manufacturer failed, categoryId={}, value={}", categoryId, value, e);
            throw new BusinessException(ResponseCode.FAILURE, "厂家新增失败");
        }
    }

    @Override
    public void deleteManufacturer(Long categoryId, String value) {
        validateCategoryId(categoryId);
        deleteValue(
                () -> metadataMapper.deleteManufacturer(categoryId, value),
                "厂家不存在",
                "厂家删除失败",
                "delete manufacturer failed, categoryId={}, value={}",
                categoryId,
                value
        );
    }

    @Override
    public List<String> findModelSpecs(Long categoryId) {
        validateCategoryId(categoryId);
        try {
            return metadataMapper.findModelSpecsByCategoryId(categoryId);
        } catch (Exception e) {
            log.error("query model specs failed, categoryId={}", categoryId, e);
            throw new BusinessException(ResponseCode.FAILURE, "型号规格查询失败");
        }
    }

    @Override
    public void addModelSpec(Long categoryId, String value) {
        validateCategoryId(categoryId);
        try {
            if (metadataMapper.countModelSpec(categoryId, value) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "型号规格已存在");
            }
            metadataMapper.insertModelSpec(categoryId, value);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add model spec failed, categoryId={}, value={}", categoryId, value, e);
            throw new BusinessException(ResponseCode.FAILURE, "型号规格新增失败");
        }
    }

    @Override
    public void deleteModelSpec(Long categoryId, String value) {
        validateCategoryId(categoryId);
        deleteValue(
                () -> metadataMapper.deleteModelSpec(categoryId, value),
                "型号规格不存在",
                "型号规格删除失败",
                "delete model spec failed, categoryId={}, value={}",
                categoryId,
                value
        );
    }

    @Override
    public List<String> findBatchNumbers(Long categoryId) {
        validateCategoryId(categoryId);
        try {
            return metadataMapper.findBatchNumbersByCategoryId(categoryId);
        } catch (Exception e) {
            log.error("query batch numbers failed, categoryId={}", categoryId, e);
            throw new BusinessException(ResponseCode.FAILURE, "批号查询失败");
        }
    }

    @Override
    public void addBatchNumber(Long categoryId, String value) {
        validateCategoryId(categoryId);
        try {
            if (metadataMapper.countBatchNumber(categoryId, value) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "批号已存在");
            }
            metadataMapper.insertBatchNumber(categoryId, value);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add batch number failed, categoryId={}, value={}", categoryId, value, e);
            throw new BusinessException(ResponseCode.FAILURE, "批号新增失败");
        }
    }

    @Override
    public void deleteBatchNumber(Long categoryId, String value) {
        validateCategoryId(categoryId);
        deleteValue(
                () -> metadataMapper.deleteBatchNumber(categoryId, value),
                "批号不存在",
                "批号删除失败",
                "delete batch number failed, categoryId={}, value={}",
                categoryId,
                value
        );
    }

    private void validateCategoryId(Long categoryId) {
        if (categoryId == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "categoryId不能为空");
        }
        if (categoryMapper.countById(categoryId) == 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "类别不存在");
        }
    }

    private void deleteValue(DeleteAction action,
                             String notFoundMessage,
                             String errorMessage,
                             String logPattern,
                             Long categoryId,
                             String value) {
        try {
            int affected = action.execute();
            if (affected == 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, notFoundMessage);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error(logPattern, categoryId, value, e);
            throw new BusinessException(ResponseCode.FAILURE, errorMessage);
        }
    }

    @FunctionalInterface
    private interface DeleteAction {
        int execute();
    }
}
