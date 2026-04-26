package com.contoso.retail.ordersvc.model.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data @Builder
public class RtlPagedResponse<T> {
    private List<T> items;
    private long totalItemCount;
    private int currentPage;
    private int pageSize;
    private int totalPageCount;
    private boolean hasNextPage;
    private boolean hasPreviousPage;

    public static <T> RtlPagedResponse<T> of(List<T> items, long totalCount, int page, int pageSize) {
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        return RtlPagedResponse.<T>builder()
                .items(items)
                .totalItemCount(totalCount)
                .currentPage(page)
                .pageSize(pageSize)
                .totalPageCount(totalPages)
                .hasNextPage(page < totalPages)
                .hasPreviousPage(page > 1)
                .build();
    }
}
