package cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Keyword {
    private Long id;
    private String keyword;
    private Long category;
}
