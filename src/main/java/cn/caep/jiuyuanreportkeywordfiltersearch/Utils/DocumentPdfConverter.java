package cn.caep.jiuyuanreportkeywordfiltersearch.Utils;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class DocumentPdfConverter {

    @Value("${preview.soffice-path:soffice}")
    private String sofficePath;

    @Value("${file.upload-path-pdf}")
    private String pdfOutputPath;

    public String convertWordToPdf(File sourceFile) {
        try {
            Files.createDirectories(Path.of(pdfOutputPath));
            String targetFileName = replaceExtension(sourceFile.getName(), ".pdf");
            Path targetPath = Path.of(pdfOutputPath, targetFileName);
            Files.deleteIfExists(targetPath);

            List<String> command = new ArrayList<>();
            command.add(sofficePath);
            command.add("--headless");
            command.add("--convert-to");
            command.add("pdf");
            command.add("--outdir");
            command.add(pdfOutputPath);
            command.add(sourceFile.getAbsolutePath());

            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();

            String output;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                output = reader.lines().reduce("", (a, b) -> a + b + System.lineSeparator());
            }

            boolean finished = process.waitFor(60, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new BusinessException(ResponseCode.FAILURE, "Word转PDF超时");
            }
            if (process.exitValue() != 0) {
                throw new BusinessException(ResponseCode.FAILURE, "Word转PDF失败: " + output.trim());
            }
            if (!Files.exists(targetPath)) {
                throw new BusinessException(ResponseCode.FAILURE, "Word转PDF失败，未生成PDF文件");
            }
            return targetPath.toString();
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            throw new BusinessException(ResponseCode.FAILURE, "Word转PDF失败，请确认服务器已安装LibreOffice");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ResponseCode.FAILURE, "Word转PDF被中断");
        }
    }

    private String replaceExtension(String fileName, String newExtension) {
        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return fileName + newExtension;
        }
        return fileName.substring(0, index) + newExtension;
    }
}
