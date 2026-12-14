package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;
import utb.fai.soapservice.Repository.AuthorRepository;
import utb.fai.soapservice.Repository.BookRepository;

/**
 * Servis obsahujici aplikacni logiky pro praci s daty (knihy a autori)
 */
@Service
@Transactional
public class LibraryService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    public AuthorPersistent getAuthor(long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ServiceFaultException("Author " + authorId + " not found"));
    }

    public BookPersistent getBook(long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ServiceFaultException("Book " + bookId + " not found"));
    }

    public BookPersistent createBook(String title, long authorId) {
        requireValue(title, "title");

        BookPersistent book = new BookPersistent();
        book.setTitle(title);
        book.setAuthor(getAuthor(authorId));
        return bookRepository.save(book);
    }

    public BookPersistent updateBook(long bookId, String title, long authorId) {
        BookPersistent book = getBook(bookId);
        requireValue(title, "title");

        book.setTitle(title);
        book.setAuthor(getAuthor(authorId));
        return bookRepository.save(book);
    }

    public void deleteBook(long bookId) {
        bookRepository.delete(getBook(bookId));
    }

    public AuthorPersistent createAuthor(String name, String surname) {
        requireSingleWord(name, "name");
        requireSingleWord(surname, "surname");

        AuthorPersistent author = new AuthorPersistent();
        author.setName(name);
        author.setSurname(surname);
        return authorRepository.save(author);
    }

    public void deleteAuthor(long authorId) {
        AuthorPersistent author = getAuthor(authorId);
        bookRepository.deleteByAuthorId(authorId);
        authorRepository.delete(author);
    }

    private static void requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ServiceFaultException(field + " must not be empty");
        }
    }

    private static void requireSingleWord(String value, String field) {
        requireValue(value, field);
        if (value.codePoints().anyMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c))) {
            throw new ServiceFaultException(field + " must be a single word");
        }
    }

}
