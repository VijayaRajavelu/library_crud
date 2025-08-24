package com.vj.librarymgmt.pojo;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequest {

    @NotBlank(message = "Title is required")
//    @Pattern(regexp = "[^0-9]*", message = "Title must not contain numbers")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must be at most 255 characters")
    private String author;

    @NotBlank(message = "ISBN is required")
    private String isbn;

    @NotNull(message = "Published year is required")
    @Min(value = 1000, message = "Published year must be a 4-digit number")
    @Max(value = 9999, message = "Published year must be a 4-digit number")
    private int publishedYear;

    @NotBlank(message = "Edition is required")
    @Size(max = 100, message = "Edition must be at most 100 characters")
    private String edition;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must be at most 100 characters")
    private String category;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be zero or positive")
    private Double price;

    @NotNull(message = "Availability is required")
    private boolean availability;

}
