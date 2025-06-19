package org.example.utils.MapperDAO;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.File;
import java.io.IOException;
import java.util.List;

//TODO: Implementar manejo de errores
public class JsonDaoMapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> List<T> map(String filePath, Class<T> clazz) throws IOException {
        File file = new File(filePath);
        CollectionType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, clazz);
        return objectMapper.readValue(file, listType);
    }
}
