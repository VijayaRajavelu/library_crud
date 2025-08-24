package com.vj.librarymgmt.service.impl;

import com.vj.librarymgmt.exception.BookAlreadyLentException;
import com.vj.librarymgmt.exception.BookNotFoundException;
import com.vj.librarymgmt.exception.DuplicateException;
import com.vj.librarymgmt.exception.InvalidBookDataException;
import com.vj.librarymgmt.model.BookEntity;
import com.vj.librarymgmt.pojo.BookRequest;
import com.vj.librarymgmt.pojo.BookResponse;
import com.vj.librarymgmt.repository.BookRepository;
import com.vj.librarymgmt.service.BookService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookServiceImpl.class);


    @Autowired
    private BookRepository bookRepository;


    // convert DTO to Entity
    private BookEntity convertRequestToEntity(BookRequest request) {
        return BookEntity.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .publishedYear(request.getPublishedYear())
                .edition(request.getEdition())
                .price(request.getPrice())
                .category(request.getCategory())
                .availability(request.isAvailability())
                .isbn(request.getIsbn())
                .build();
    }

    // convert Entity to DTO response
    private BookResponse convertEntityToResponse(BookEntity entity) {
        return BookResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .author(entity.getAuthor())
                .publishedYear(entity.getPublishedYear())
                .edition(entity.getEdition())
                .price(entity.getPrice())
                .category(entity.getCategory())
                .availability(entity.isAvailability())
                .issuedDate(entity.getIssuedDate())
                .returnDate(entity.getReturnDate())
                .isbn(entity.getIsbn())
                .build();
    }



    public BookResponse addBook (BookRequest bookRequest) {


        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new DuplicateException("A book with ISBN:" + bookRequest.getIsbn() + " already exists.");
        }

        BookEntity bookEntity = convertRequestToEntity(bookRequest);
        BookEntity savedBook = bookRepository.save(bookEntity);
        return convertEntityToResponse(savedBook);
    }


    @Override
    public List<BookResponse> getAllBooks() {
        List<BookEntity> listOfEntities = bookRepository.findAll();

        if (listOfEntities.isEmpty()) {
            throw new BookNotFoundException("No books available in the library.");
        }

        return listOfEntities.stream()
                .map(this::convertEntityToResponse)
                .collect(Collectors.toList());
    }


    //// i have to return only duplicate book when adding multiple books

    @Override
    @Transactional
    public List<BookResponse> addMultipleBooks(List<BookRequest> bookRequests) {
        if (bookRequests == null || bookRequests.isEmpty()) {
            throw new InvalidBookDataException("Book list is empty or null.");
        }

        List<BookEntity> entities = bookRequests.stream()
                .map(this::convertRequestToEntity)
                .collect(Collectors.toList());

        // Check for duplicates before saving
        for (BookEntity entity : entities) {
            Optional<BookEntity> existingBook = bookRepository.findByIsbn(entity.getIsbn());
            if (existingBook.isPresent()) {
                throw new DuplicateException("A book with ISBN:" + entity.getIsbn() + " already exists.");
            }
        }

        List<BookEntity> savedEntities = bookRepository.saveAll(entities);

        return savedEntities.stream()
                .map(this::convertEntityToResponse)
                .collect(Collectors.toList());
    }


    @Override
    public long getTotalBooks() {
        return bookRepository.count();
    }


    @Override
    public BookResponse findBookByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new InvalidBookDataException("ISBN cannot be null or empty");
        }

        BookEntity book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        return convertEntityToResponse(book);
    }


    public void deleteBookByIsbn(String isbn) {
        // Check if the book exists
        BookEntity book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        // Perform the deletion
        bookRepository.delete(book);
    }


    public boolean deleteBookById(Long id) {
        Optional<BookEntity> optionalBook = bookRepository.findById(id);
        if (optionalBook.isPresent()) {
            bookRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }


    @Override
    public List<BookResponse> searchBooks(String title, String author, String category, boolean availability) {
        List<BookEntity> books = bookRepository.searchBooks(title, author, category, availability);

        if (books.isEmpty()) {
            throw new BookNotFoundException("No books found matching the criteria.");
        }

        // Convert BookEntity list to BookResponse list
        return books.stream()
                .map(this::convertEntityToResponse)
                .collect(Collectors.toList());
    }


    public BookEntity lendBook(Long id) {
        Optional<BookEntity> optionalBook = bookRepository.findById(id);

        if (optionalBook.isPresent()) {
            BookEntity book = optionalBook.get();
            if (book.isAvailability()) {
                book.setIssuedDate(LocalDate.now());
                book.setReturnDate(LocalDate.now().plusDays(10));
                book.setAvailability(false);
                return bookRepository.save(book); // return the saved book
            } else {
                throw new BookAlreadyLentException("Sorry, this book is already issued.");
            }
        }
        throw new BookNotFoundException("Book not found.");
    }


    public String returnBook(Long id) {
        Optional<BookEntity> optionalBook = bookRepository.findById(id);

        if (optionalBook.isPresent()) {
            if (!(optionalBook.get().isAvailability())) {
                BookEntity book = optionalBook.get();
                LocalDate returnDate = book.getReturnDate();
                if (LocalDate.now().isAfter(returnDate)) {
                    book.setAvailability(true);
                    book.setIssuedDate(null);
                    book.setReturnDate(null);
                    bookRepository.save(book);
                    return "Warning: Book return date has passed. Please return it on time!";
                } else {
                    book.setAvailability(true);
                    book.setIssuedDate(null);
                    book.setReturnDate(null);
                    bookRepository.save(book);
                    return "Thank you! Book returned successfully.";
                }
            } else {
                return "Enter the correct id";
            }
        }
        return "Book not found.";
    }
}