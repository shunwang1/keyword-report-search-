package cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class Report {
    private Long ID;
    private String fileName;
    @JsonIgnore
    private String filePath;
    private Integer fileType;
    @JsonIgnore
    private String filePathPdf;
    private Long category;
    private String componentCategory;
    private String manufacturerName;
    private String modelSpec;
    private String batchNumber;
    private Date uploadTime;
    private Integer status;
}
