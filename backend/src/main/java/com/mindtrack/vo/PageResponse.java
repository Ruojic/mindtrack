package com.mindtrack.vo;

import lombok.Data;
import java.util.List;

@Data
public class PageResponse<T> {
    private Long total;
    private Integer page;
    private Integer size;
    private List<T> records;
    
    public static <T> PageResponse<T> of(Long total, Integer page, Integer size, List<T> records) {
        PageResponse<T> response = new PageResponse<>();
        response.setTotal(total);
        response.setPage(page);
        response.setSize(size);
        response.setRecords(records);
        return response;
    }
}
