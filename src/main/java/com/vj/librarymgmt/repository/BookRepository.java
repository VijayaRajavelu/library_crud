package com.vj.librarymgmt.repository;

import com.vj.librarymgmt.model.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {


    boolean existsByIsbn(String isbn);

    Optional<BookEntity> findByIsbn(String isbn);







    // Find a book by ISBN number
   // BookEntity findByIsbn(String isbn);

    // Custom query method to find books by title, author, category, and availability
    List<BookEntity> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrCategoryContainingIgnoreCaseAndAvailability(
            String title, String author, String category, boolean availability);


    @Query(
            value = """
        SELECT * FROM books b
        WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', CAST(:title AS TEXT), '%')))
          AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', CAST(:author AS TEXT), '%')))
          AND (:category IS NULL OR LOWER(b.category) LIKE LOWER(CONCAT('%', CAST(:category AS TEXT), '%')))
          AND b.availability = :availability
    """,
            nativeQuery = true
    )
    List<BookEntity> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("category") String category,
            @Param("availability") boolean availability
    );

}
