package se.linda.library.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import se.linda.library.dto.request.BookRequest;
import se.linda.library.exception.DuplicateItemException;
import se.linda.library.exception.ItemNotFoundException;
import se.linda.library.mapper.BookMapper;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.BookFormat;
import se.linda.library.model.enums.FanficType;
import se.linda.library.repository.BookRepository;

import java.util.*;


@Service
@Transactional
@Slf4j
public class BookService {

    final BookRepository bookRepository;
    final BookMapper bookMapper;

    public BookService(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    public Book save (Book book){
        if (book == null){

            log.warn("Attempted to save null book");
            // Todo Change exceptions later
            throw new IllegalArgumentException("Book cannot be null");
        }
        log.info("Saving book: {}", book.getTitle());
        return bookRepository.save(book);
    }

    public List <Book> getAll(){
        return bookRepository.findAll();
    }

    public Book getById (Long id){
        return bookRepository.findById(id).orElseThrow(()

            ->{ log.warn("Book not found with id: {}", id);
               return new ItemNotFoundException("Book with id " + id + " not found");});
    }

    public void deleteById (Long id){
        if (!bookRepository.existsById(id)) {

            log.warn("Book not found with id: {}", id);
            throw new ItemNotFoundException("Book with id " + id + " not found");
        }
        log.info("deleted book with id: {}", id);
        bookRepository.deleteById(id);
    }

    public List<Book> searchByAuthor (String author){

        if (author == null || author.isBlank()){
            log.warn("Author cannot be null or blank");
            throw new IllegalArgumentException("Author cannot be null or blank");
        }
        log.info("Found by Author: {}", author);
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    public List<Book> searchByBookFormat (BookFormat format) {
        if (format == null){
            log.warn("BookFormat can't be null");
            throw new IllegalArgumentException("BookFormat can't be null");
        }
        log.info("Found by book format: {}", format);
        return bookRepository.findByBookFormat(format);
    }

    public List<Book>  searchByFanficType (FanficType type){
        if (type == null){

            log.warn("FanficType can't be null");
            throw new IllegalArgumentException("FanficType can't be null");
        }
        log.info("Found by fanfic type: {}", type);
        return bookRepository.findByFanficType(type);
    }

    public List<Book> searchByFandom (String fandom){

        if (fandom == null || fandom.isBlank()){
            log.warn("Fandom can't be null or blank");
            throw new IllegalArgumentException("Fandom can't be null or blank");
        }
        log.info("Found by fandom: {}", fandom);
        return bookRepository.findByFandomContainingIgnoreCase(fandom);
    }

    public List<String> getAllAuthors(){
        return bookRepository.findDistinctAuthors();
    }

    public List<String> getAllFandoms(){
        return bookRepository.findDistinctFandoms();
    }

    public void checkNotDuplicate(String title, Collection<String> authors, BookFormat bookFormat){
        checkNotDuplicate(title, authors, bookFormat, null);
    }

    public void checkNotDuplicate(String title, Collection<String> authors, BookFormat bookFormat, Long excludedId){
        String newTitle = normalize(title);
        Set<String> newAuthor = normalizeAll(authors);
        List<Book> existingBooks = bookRepository.findByBookFormat(bookFormat);

        for (Book book : existingBooks) {
            if(excludedId != null && excludedId.equals(book.getId())){
                continue;
            }
            if(normalize(book.getTitle()).equals(newTitle) && normalizeAll(book.getAuthor()).equals(newAuthor)){
                log.warn("Duplicate book found, existing id: {}", book.getId());
                throw new DuplicateItemException("Book already exists (id " + book.getId() + ")");
            }
        }
    }

    public Book update(Long id, BookRequest request, boolean allowDuplicate){
        Book book = getById(id);

        if(!allowDuplicate){
            checkNotDuplicate(request.title(), request.author(), request.bookFormat(), id);
        }

        bookMapper.updateEntity(book, request);
        return bookRepository.save(book);
    }

    //small help methods
    private static String normalize(String text){
        if (text == null){
            return "";
        }
        return text.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    private static Set<String> normalizeAll(Collection<String> listText ){
        if (listText == null) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();
        for (String text : listText) {
            String n = normalize(text);
            if(!n.isBlank()){
                result.add(n);
            }
        }
        return result;
    }
}
