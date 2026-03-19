package cn.caep.jiuyuanreportkeywordfiltersearch.Utils;

import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.Trie;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AhoCorasickUtil {
    public Trie buildTrie(List<String> keywords) {
        Trie.TrieBuilder builder = Trie.builder().ignoreOverlaps();
        for (String keyword : keywords) {
            builder.addKeyword(keyword);
        }
        return builder.build();
    }

    public Set<String> match(Trie trie, String text) {
        Collection<Emit> emits = trie.parseText(text);
        return emits.stream()
                .map(Emit::getKeyword)
                .collect(Collectors.toSet());
    }
}
