package org.example.fuentedinamica.models.dtos;


import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
public class PageResponseDTO<T> {
    private List<T> content;
    private Integer totalPages;
    private Integer number;
    private Integer size;
    private Long totalElements;

    public static <T> PageResponseDTO<T> fromPage(Page<T> page) {
        PageResponseDTO<T> dto = new PageResponseDTO<>();
        dto.content = page.getContent();
        dto.totalPages = page.getTotalPages();
        dto.number = page.getNumber();
        dto.size = page.getSize();
        dto.totalElements = page.getTotalElements();
        return dto;
    }
}
