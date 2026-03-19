package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Keyword;

import java.util.List;

public interface KeywordService {

    void insertKeyword(Keyword keyword);
    List<String> findKeywordsByCategory(Long category);
    void deleteKeywordByCategoryAndKeyword(Long category, String keyword);
    void updateKeywordByCategoryAndKeyword(Long category, String oldKeyword, String newKeyword);

}
