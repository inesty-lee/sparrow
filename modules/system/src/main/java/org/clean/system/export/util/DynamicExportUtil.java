package org.clean.system.export.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.clean.system.export.vo.ExportColumnConfig;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class DynamicExportUtil {

    public static byte[] export(List<?> data, List<ExportColumnConfig> columns, String sheetName) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            List<List<String>> heads = buildHeads(columns);
            List<List<Object>> dataList = buildDataList(data, columns);

            HorizontalCellStyleStrategy styleStrategy = buildStyleStrategy();

            EasyExcel.write(outputStream)
                    .head(heads)
                    .sheet(sheetName)
                    .registerWriteHandler(styleStrategy)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .doWrite(dataList);

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    private static List<List<String>> buildHeads(List<ExportColumnConfig> columns) {
        List<List<String>> heads = new ArrayList<>();
        for (ExportColumnConfig column : columns) {
            if (column.getChildren() != null && !column.getChildren().isEmpty()) {
                for (ExportColumnConfig child : column.getChildren()) {
                    List<String> head = new ArrayList<>();
                    head.add(column.getTitle());
                    head.add(child.getTitle());
                    heads.add(head);
                }
            } else {
                List<String> head = new ArrayList<>();
                head.add(column.getTitle());
                heads.add(head);
            }
        }
        return heads;
    }

    private static List<List<Object>> buildDataList(List<?> data, List<ExportColumnConfig> columns) {
        List<List<Object>> dataList = new ArrayList<>();
        for (Object obj : data) {
            List<Object> row = new ArrayList<>();
            for (ExportColumnConfig column : columns) {
                if (column.getChildren() != null && !column.getChildren().isEmpty()) {
                    for (ExportColumnConfig child : column.getChildren()) {
                        Object value = getFieldValue(obj, child.getField());
                        row.add(value != null ? value.toString() : "");
                    }
                } else {
                    Object value = getFieldValue(obj, column.getField());
                    row.add(value != null ? value.toString() : "");
                }
            }
            dataList.add(row);
        }
        return dataList;
    }

    private static Object getFieldValue(Object obj, String fieldName) {
        try {
            Class<?> clazz = obj.getClass();
            Field field = findField(clazz, fieldName);
            if (field == null) {
                return "";
            }
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            return "";
        }
    }

    private static Field findField(Class<?> clazz, String fieldName) {
        while (clazz != null) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }

    private static HorizontalCellStyleStrategy buildStyleStrategy() {
        WriteCellStyle headStyle = new WriteCellStyle();
        headStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        WriteFont headFont = new WriteFont();
        headFont.setFontHeightInPoints((short) 12);
        headFont.setBold(true);
        headStyle.setWriteFont(headFont);

        WriteCellStyle contentStyle = new WriteCellStyle();
        contentStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        return new HorizontalCellStyleStrategy(headStyle, contentStyle);
    }
}
