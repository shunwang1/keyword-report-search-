package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Keyword;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.KeywordMappers.KeywordMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.KeywordTrieService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.AhoCorasickUtil;
import jakarta.annotation.Resource;
import org.ahocorasick.trie.Trie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class KeywordTrieServiceImpl implements KeywordTrieService {

    @Resource
    private KeywordMapper keywordMapper;

    @Resource
    private AhoCorasickUtil ahoCorasickUtil;

    private final Map<Long, Trie> trieCache = new ConcurrentHashMap<>();
    private final Map<Long, Map<String, Long>> keywordIdCache = new ConcurrentHashMap<>();

    public Trie getTrie(Long category) {

        if (!trieCache.containsKey(category)) {

            List<Keyword> list =
                    keywordMapper.findByCategory(category);

            List<String> keywords = list.stream()
                    .map(Keyword::getKeyword)
                    .toList();

            Trie trie = ahoCorasickUtil.buildTrie(keywords);

            Map<String, Long> idMap = list.stream()
                    .collect(Collectors.toMap(
                            Keyword::getKeyword,
                            Keyword::getId
                    ));

            trieCache.put(category, trie);
            keywordIdCache.put(category, idMap);
        }

        return trieCache.get(category);
    }

    @Override
    public Map<String, Long> getKeywordIdMap(Long category) {
        getTrie(category);
        return keywordIdCache.get(category);
    }

    @Override
    public void refresh(Long category) {
        trieCache.remove(category);
        keywordIdCache.remove(category);
    }


}
