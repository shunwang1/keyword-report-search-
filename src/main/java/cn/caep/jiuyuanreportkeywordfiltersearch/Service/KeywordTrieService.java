package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import org.ahocorasick.trie.Trie;

import java.util.Map;

public interface KeywordTrieService {

    Trie getTrie(Long category);

    void refresh(Long category);

    Map<String, Long> getKeywordIdMap(Long category);
}
