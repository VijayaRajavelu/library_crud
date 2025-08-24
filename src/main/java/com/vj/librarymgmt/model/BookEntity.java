package com.vj.librarymgmt.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Title is required")
//    @Pattern(regexp = "[^0-9]*", message = "Name must not contain numbers")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must be at most 255 characters")
    private String author;

    @NotNull(message = "Published year is required")
    @Min(value = 1000, message = "Published year must be a 4-digit number")
    @Max(value = 9999, message = "Published year must be a 4-digit number")
    private int publishedYear;

    @NotBlank(message = "Edition is required")
    @Size(max = 100, message = "Edition must be at most 100 characters")
    private String edition;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be zero or positive")
    private Double price;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must be at most 100 characters")
    private String category;

    @NotNull(message = "Availability is required")
    private boolean availability;

    private LocalDate issuedDate;
    private LocalDate returnDate;

    @NotBlank(message = "ISBN is required")
    @Column(unique = true)
    private String isbn;

    @PrePersist
    @PreUpdate
    private void setReturnDate() {
        if (issuedDate != null && returnDate == null) {
            returnDate = issuedDate.plusDays(10);
        }
    }
}