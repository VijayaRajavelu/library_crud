package com.vj.librarymgmt.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {

    private Long id;
    private String title;
    private String author;
    private int publishedYear;
    private String edition;
    private Double price;
    private String category;
    //@JsonIgnore
    private boolean availability;
    private LocalDate issuedDate;
    private LocalDate returnDate;
    private String isbn;

}
