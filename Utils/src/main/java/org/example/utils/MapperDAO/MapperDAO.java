package org.example.utils.MapperDAO;

import java.io.IOException;
import java.util.List;

public class MapperDAO {
    public static <T> List<T> map(String path, Class<T> clazz) throws IOException {
        String extension = getFileExtension(path);
        return switch (extension.toLowerCase()) {
            case "json" -> JsonDaoMapper.map(path, clazz);
            case "csv" -> CsvDaoMapper.map(path, clazz);
            // case "xml" -> XmlDaoMapper.map(path, clazz); // opcional
            default -> throw new UnsupportedOperationException("Formato no soportado: " + extension);
        };
    }

    private static String getFileExtension(String path) {
        return path.substring(path.lastIndexOf('.') + 1);
    }
}
