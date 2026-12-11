package org.clean.system.common.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.List;
import java.util.UUID;

/**
 * Excel 导出工具类
 */
@Slf4j
public class ExcelExportUtil {

    /**
     * 导出目录（可配置）
     */
    private static final String EXPORT_DIR = System.getProperty("user.dir") + "/export/";

    static {
        // 确保导出目录存在
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * 导出 Excel 文件
     *
     * @param data      数据列表
     * @param clazz     数据类型（带 @ExcelProperty 注解）
     * @param sheetName Sheet 名称
     * @return 文件路径
     */
    public static <T> String export(List<T> data, Class<T> clazz, String sheetName) {
        String fileName = UUID.randomUUID().toString().replace("-", "") + ".xlsx";
        String filePath = EXPORT_DIR + fileName;

        try {
            EasyExcel.write(filePath, clazz)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet(sheetName)
                    .doWrite(data);
            log.info("Excel 导出成功：{}", filePath);
            return filePath;
        } catch (Exception e) {
            log.error("Excel 导出失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件下载路径（相对路径）
     */
    public static String getDownloadUrl(String filePath) {
        // 返回可下载的路径，实际项目中可能需要配置文件服务器
        return "/export/" + new File(filePath).getName();
    }
}
