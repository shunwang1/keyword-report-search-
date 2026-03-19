package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Keyword;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.KeywordMappers.KeywordMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.KeywordService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.KeywordTrieService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class KeywordServiceImpl implements KeywordService {


    @Resource
    private KeywordMapper keywordMapper;

    @Resource
    private KeywordTrieService keywordTrieService;

    @Override
    public void insertKeyword(Keyword keyword) {
        try {
            keywordMapper.insertKeyword(keyword);
            keywordTrieService.refresh(keyword.getCategory());
        } catch (Exception e) {
            if (isDuplicateKeywordCategory(e)) {
                log.info("duplicate keyword-category ignored, keyword={}, category={}",
                        keyword.getKeyword(), keyword.getCategory());
                return;
            }
            log.error("insert keyword failed, keyword={}", keyword, e);
            throw new BusinessException(ResponseCode.FAILURE, "关键词保存失败");
        }
    }

    @Override
    public List<String> findKeywordsByCategory(Long category) {
        try {
            return keywordMapper.findByCategory(category)
                    .stream()
                    .map(Keyword::getKeyword)
                    .toList();
        } catch (Exception e) {
            log.error("query keywords failed, category={}", category, e);
            throw new BusinessException(ResponseCode.FAILURE, "关键词查询失败");
        }
    }

    @Override
    @Transactional
    public void deleteKeywordByCategoryAndKeyword(Long category, String keyword) {
        try {
            keywordMapper.deleteRelationsByKeywordAndCategory(keyword, category);
            int affected = keywordMapper.deleteKeywordByCategoryAndKeyword(keyword, category);
            if (affected == 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, "关键词不存在");
            }
            keywordTrieService.refresh(category);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("delete keyword failed, category={}, keyword={}", category, keyword, e);
            throw new BusinessException(ResponseCode.FAILURE, "关键词删除失败");
        }
    }

    @Override
    @Transactional
    public void updateKeywordByCategoryAndKeyword(Long category, String oldKeyword, String newKeyword) {
        try {
            int affected = keywordMapper.updateKeywordByCategoryAndKeyword(category, oldKeyword, newKeyword);
            if (affected == 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, "关键词不存在");
            }
            keywordTrieService.refresh(category);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            if (isDuplicateKeywordCategory(e)) {
                throw new BusinessException(ResponseCode.CONFLICT, "更新后关键词已存在");
            }
            log.error("update keyword failed, category={}, oldKeyword={}, newKeyword={}",
                    category, oldKeyword, newKeyword, e);
            throw new BusinessException(ResponseCode.FAILURE, "关键词更新失败");
        }
    }

    private boolean isDuplicateKeywordCategory(Throwable e) {
        Throwable current = e;
        while (current != null) {
            String msg = current.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase();
                if (lower.contains("uk_keyword_category")
                        || lower.contains("violate unique constraint")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }



}
