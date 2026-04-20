package be.arafat.ghaphiqll.resolver;

import be.arafat.ghaphiqll.dto.BookDto;
import be.arafat.ghaphiqll.entities.Book;
import be.arafat.ghaphiqll.entities.User;
import be.arafat.ghaphiqll.mappers.BookMapper;
import be.arafat.ghaphiqll.model.CreatBookInput;
import be.arafat.ghaphiqll.repositories.BookRepository;
import be.arafat.ghaphiqll.repositories.UserRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Controller
public class BookResolver {
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookMapper bookMapper;

    public BookResolver(BookRepository bookRepository, UserRepository userRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.bookMapper = bookMapper;
    }

    @QueryMapping
    public BookDto book(@Argument Long id) {
        return bookRepository.findById(id).map(bookMapper::toDto).orElse(null);
    }

    @QueryMapping
    public Iterable<BookDto> books() {
        return bookRepository.findAll().stream().map(bookMapper::toDto).collect(Collectors.toList());
    }

    @MutationMapping
    public BookDto createBook(@Argument CreatBookInput input) {
        System.out.println("Creating book with name: " + input.getName() + ", publisher: " + input.getPublisher() + ", for userId: " + input.getUserId());
        User user = userRepository.findById(input.getUserId()).orElse(null);
        if (user == null) {
            throw new RuntimeException("User not found with id: " + input.getUserId());
        }
        Book book= new Book(input.getName(), input.getPublisher(), user);
        return bookMapper.toDto(bookRepository.save(book));
    }

}
