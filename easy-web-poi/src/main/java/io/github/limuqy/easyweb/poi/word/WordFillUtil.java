package io.github.limuqy.easyweb.poi.word;

import cn.hutool.core.bean.DynaBean;
import com.deepoove.poi.XWPFTemplate;
import io.github.limuqy.easyweb.core.exception.BusinessException;
import io.github.limuqy.easyweb.core.util.ObjectUtil;
import io.github.limuqy.easyweb.core.util.URLUtil;
import io.github.limuqy.easyweb.poi.word.config.WordFillOptions;
import io.github.limuqy.easyweb.poi.word.support.WordFillConverter;
import io.github.limuqy.easyweb.poi.word.support.WordFillSupport;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Word 模板填充工具类。
 */
public final class WordFillUtil {

    private static final String SUFFIX_DOCX = ".docx";
    private static final String CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private WordFillUtil() {
    }

    // ---------- 输入流 → 输出流 ----------

    public static void fill(InputStream templateIn, Map<String, Object> data, OutputStream out) {
        fill(templateIn, data, out, WordFillOptions.defaults());
    }

    public static void fill(InputStream templateIn, Map<String, Object> data, OutputStream out,
                            WordFillOptions options) {
        ObjectUtil.isEmpty(templateIn, "模板输入流不能为空！");
        ObjectUtil.isEmpty(out, "输出流不能为空！");
        ObjectUtil.isEmpty(options, "填充配置不能为空！");
        try (XWPFTemplate template = XWPFTemplate.compile(templateIn, options.getConfigure())) {
            Map<String, Object> renderData = WordFillConverter.convert(data, options);
            template.render(renderData);
            afterRender(template, options);
            template.write(out);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "Word 文档填充失败：%s", e.getMessage());
        }
    }

    // ---------- 模板文件 → 输出文件 ----------

    public static void fill(File templateFile, Map<String, Object> data, File outputFile) {
        fill(templateFile, data, outputFile, WordFillOptions.defaults());
    }

    public static void fill(File templateFile, Map<String, Object> data, File outputFile, WordFillOptions options) {
        ObjectUtil.isEmpty(templateFile, "模板文件不能为空！");
        ObjectUtil.isEmpty(outputFile, "输出文件不能为空！");
        try (InputStream in = Files.newInputStream(templateFile.toPath());
             OutputStream out = Files.newOutputStream(outputFile.toPath())) {
            fill(in, data, out, options);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "Word 文档填充失败：%s", e.getMessage());
        }
    }

    public static void fill(String templatePath, Map<String, Object> data, String outputPath) {
        fill(new File(templatePath), data, new File(outputPath));
    }

    public static void fill(String templatePath, Map<String, Object> data, String outputPath, WordFillOptions options) {
        fill(new File(templatePath), data, new File(outputPath), options);
    }

    public static void fill(Path templatePath, Map<String, Object> data, Path outputPath) {
        fill(templatePath, data, outputPath, WordFillOptions.defaults());
    }

    public static void fill(Path templatePath, Map<String, Object> data, Path outputPath, WordFillOptions options) {
        ObjectUtil.isEmpty(templatePath, "模板文件路径不能为空！");
        ObjectUtil.isEmpty(outputPath, "输出文件路径不能为空！");
        try (InputStream in = Files.newInputStream(templatePath);
             OutputStream out = Files.newOutputStream(outputPath)) {
            fill(in, data, out, options);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "Word 文档填充失败：%s", e.getMessage());
        }
    }

    // ---------- 模板文件 → 输出流 ----------

    public static void fill(File templateFile, Map<String, Object> data, OutputStream out) {
        fill(templateFile, data, out, WordFillOptions.defaults());
    }

    public static void fill(File templateFile, Map<String, Object> data, OutputStream out, WordFillOptions options) {
        ObjectUtil.isEmpty(templateFile, "模板文件不能为空！");
        try (InputStream in = Files.newInputStream(templateFile.toPath())) {
            fill(in, data, out, options);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "Word 文档填充失败：%s", e.getMessage());
        }
    }

    public static void fill(String templatePath, Map<String, Object> data, OutputStream out) {
        fill(new File(templatePath), data, out);
    }

    public static void fill(String templatePath, Map<String, Object> data, OutputStream out, WordFillOptions options) {
        fill(new File(templatePath), data, out, options);
    }

    public static void fill(Path templatePath, Map<String, Object> data, OutputStream out) {
        fill(templatePath, data, out, WordFillOptions.defaults());
    }

    public static void fill(Path templatePath, Map<String, Object> data, OutputStream out, WordFillOptions options) {
        ObjectUtil.isEmpty(templatePath, "模板文件路径不能为空！");
        try (InputStream in = Files.newInputStream(templatePath)) {
            fill(in, data, out, options);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "Word 文档填充失败：%s", e.getMessage());
        }
    }

    // ---------- 填充为字节数组 ----------

    public static byte[] fillToBytes(InputStream templateIn, Map<String, Object> data) {
        return fillToBytes(templateIn, data, WordFillOptions.defaults());
    }

    public static byte[] fillToBytes(InputStream templateIn, Map<String, Object> data, WordFillOptions options) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fill(templateIn, data, out, options);
        return out.toByteArray();
    }

    // ---------- HTTP 响应输出（次要） ----------

    public static void fillToResponse(InputStream templateIn, Map<String, Object> data, Object servletResponse,
                                      String fileName) {
        fillToResponse(templateIn, data, servletResponse, fileName, WordFillOptions.defaults());
    }

    public static void fillToResponse(InputStream templateIn, Map<String, Object> data, Object servletResponse,
                                      String fileName, WordFillOptions options) {
        OutputStream out = processResponse(fileName, servletResponse);
        fill(templateIn, data, out, options);
    }

    /**
     * 设置 HTTP 响应头并返回输出流。
     */
    public static OutputStream processResponse(String fileName, Object servletResponse) {
        fileName = fileName.endsWith(SUFFIX_DOCX) ? fileName : fileName + SUFFIX_DOCX;
        String fileTitle = URLUtil.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        DynaBean response = DynaBean.create(servletResponse);
        response.invoke("setContentType", CONTENT_TYPE + ";charset=UTF-8");
        response.invoke("setCharacterEncoding", "UTF-8");
        response.invoke("setHeader", "Access-Control-Expose-Headers", "Content-Disposition");
        response.invoke("setHeader", "content-disposition", "attachment; filename*=utf-8''" + fileTitle);
        response.invoke("setHeader", "Content-Transfer-Encoding", "binary");
        response.invoke("setHeader", "Pragma", "public");
        response.invoke("setHeader", "Cache-Control", "public");
        return (OutputStream) response.invoke("getOutputStream");
    }

    private static void afterRender(XWPFTemplate template, WordFillOptions options) {
        if (options.isReplacePageCount()) {
            WordFillSupport.replacePageCount(template.getXWPFDocument(), options.getPageCountPlaceholder());
        }
        if (options.getAfterRender() != null) {
            options.getAfterRender().accept(template.getXWPFDocument());
        }
    }
}
