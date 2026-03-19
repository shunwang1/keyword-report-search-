package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import java.util.List;

public interface MetadataService {

    List<String> findComponentCategories(Long categoryId);

    void addComponentCategory(Long categoryId, String value);

    void deleteComponentCategory(Long categoryId, String value);

    List<String> findManufacturers(Long categoryId);

    void addManufacturer(Long categoryId, String value);

    void deleteManufacturer(Long categoryId, String value);

    List<String> findModelSpecs(Long categoryId);

    void addModelSpec(Long categoryId, String value);

    void deleteModelSpec(Long categoryId, String value);

    List<String> findBatchNumbers(Long categoryId);

    void addBatchNumber(Long categoryId, String value);

    void deleteBatchNumber(Long categoryId, String value);
}
