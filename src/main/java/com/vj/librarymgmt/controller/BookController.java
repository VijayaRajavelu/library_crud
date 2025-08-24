package com.vj.librarymgmt.controller;

import com.vj.librarymgmt.error.ErrorResponse;
import com.vj.librarymgmt.exception.BookAlreadyLentException;
import com.vj.librarymgmt.exception.BookNotFoundException;
import com.vj.librarymgmt.model.BookEntity;
import com.vj.librarymgmt.pojo.*;
import com.vj.librarymgmt.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    //To add a book
    @PostMapping("/add")
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody BookRequest bookRequest) throws Exception {
        BookResponse savedBook = bookService.addBook(bookRequest); // assume already valid
        return new ResponseEntity<>(savedBook, HttpStatus.CREATED);
    }

    // To add multiple books
    @PostMapping("/addMultipleBooks")
    public ResponseEntity<List<BookResponse>> addMultipleBooks(@Valid @RequestBody List<BookRequest> bookRequests) throws Exception {
        List<BookResponse> books = bookService.addMultipleBooks(bookRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(books);
    }

    // To get all books
    @GetMapping("/allBooks")
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        List<BookResponse> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }

    //To get all books with total
    @GetMapping("/getAllBooksTotal")
    public ResponseEntity<GetAllBooksResponse> getAllBooksTotal() {
        List<BookResponse> books = bookService.getAllBooks();
        long total = bookService.getTotalBooks();

        GetAllBooksResponse response = GetAllBooksResponse.builder()
                .books(books)
                .total(total)
                .build();

        return ResponseEntity.ok(response);
    }

    // To get a book by isbn
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Object> getBookByIsbn(@PathVariable String isbn) {
        try {
            BookResponse response = bookService.findBookByIsbn(isbn);
            return ResponseEntity.ok(response);

        } catch (BookNotFoundException ex) {
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .timestamp(LocalDateTime.now())
                    .status(HttpStatus.NOT_FOUND.value())
                    .error("Not Found")
                    .message(ex.getMessage())
                    .path("/isbn/" + isbn)
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    // To delete a book by isbn
    @DeleteMapping("/deleteByIsbn/{isbn}")
    public ResponseEntity<Object> deleteBookByIsbn(@PathVariable String isbn) {
        try {
            // Call service to delete the book
            bookService.deleteBookByIsbn(isbn);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();  // No content on successful deletion

        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    // To delete a book by id
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable Long id) {
        boolean isDeleted = bookService.deleteBookById(id);

        if (isDeleted) {
            return ResponseEntity.ok("Book deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Book with ID " + id + " not found");
        }
    }


    // To search books by title, author, category, and availability
    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "true") boolean availability) {

        try {
            List<BookResponse> bookResponses = bookService.searchBooks(title, author, category, availability);
            return ResponseEntity.ok(bookResponses);

        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }


    // To lend a book
    @PostMapping("/lend/{id}")
    public ResponseEntity<Response<BookEntity>> lendBook(@PathVariable Long id) {

        try {
            BookEntity book = bookService.lendBook(id);
            String message = String.format(
                    "Book: %s by %s, ISBN: %s, Due for return on: %s.",
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getReturnDate()
            );

            Response<BookEntity> response = new Response<>(true, message, book);
            return ResponseEntity.ok(response);

        } catch (BookNotFoundException ex) {
            Response<BookEntity> response = new Response<>(false, ex.getMessage(), null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (BookAlreadyLentException ex) {
            Response<BookEntity> response = new Response<>(false, ex.getMessage(), null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (Exception ex) {
            Response<BookEntity> response = new Response<>(false, "An error occurred: " + ex.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // To return a book
    @PostMapping("/return/{id}")
    public ResponseEntity<Response<String>> returnBook(@PathVariable Long id) {
        String message = bookService.returnBook(id);
        Response<String> response = new Response<>(true, message, null);
        return ResponseEntity.ok(response);
    }

}