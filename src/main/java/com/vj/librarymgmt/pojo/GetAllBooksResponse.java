package com.vj.librarymgmt.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class GetAllBooksResponse {
    private List<BookResponse> books;
    private long total;
}