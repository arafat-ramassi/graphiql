package be.arafat.ghaphiqll.resolver;


import be.arafat.ghaphiqll.dto.UserDto;
import be.arafat.ghaphiqll.entities.Book;
import be.arafat.ghaphiqll.entities.User;
import be.arafat.ghaphiqll.exception.InvalidChampException;
import be.arafat.ghaphiqll.exception.UserNotFoundException;
import be.arafat.ghaphiqll.mappers.UserMapper;
import be.arafat.ghaphiqll.model.CreateUserInput;
import be.arafat.ghaphiqll.repositories.BookRepository;
import be.arafat.ghaphiqll.repositories.UserRepository;
import org.dataloader.DataLoader;
import org.springframework.data.domain.PageRequest;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import tools.jackson.databind.annotation.JsonAppend;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Controller
public class UserResolver {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final UserMapper userMapper;

    public UserResolver(UserRepository userRepository, BookRepository bookRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.userMapper = userMapper;
    }

    @QueryMapping
    public UserDto user(@Argument Long id){
        return userRepository.findById(id)
                .map(userMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException("User not found habibi : " + id));
    }

    @QueryMapping
    public List<UserDto> users(@Argument Integer limit, @Argument Integer offset) {
        System.out.println("Fetching users with limit: " + limit + " and offset: " + offset);
        limit = limit != null ? limit : 10; // Default limit
        offset = offset != null ? offset : 0; // Default offset
        return userRepository.findAll(PageRequest.of(offset / limit, limit))
                .getContent()
                .stream()
                .map(x -> userMapper.toDto(x))
                .toList();
    }

    @MutationMapping
    public UserDto createUser(@Argument CreateUserInput input ) {
        System.out.println("Creating user with name: " + input.getName());
        if(input.getName() == null || input.getName().trim().isEmpty()){
            throw new InvalidChampException("Name cannot be null or empty");
        }
        User user = new User(input.getName());
        return userMapper.toDto(userRepository.save(user));
    }

    @MutationMapping
    public boolean deleteUser(@Argument long id) {
        System.out.println("Deleting user with id: " + id);
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @MutationMapping
    public UserDto updateUser(@Argument Long id, @Argument String name) {
        System.out.println("✏️ Met à jour user id: " + id);
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setName(name);
            return userMapper.toDto(userRepository.save(user));
        }
        return null;
    }

    @MutationMapping
    public UserDto addBookToUser(@Argument Long userId, @Argument Long bookId) {
        System.out.println("Adding book with id: " + bookId + " to user with id: " + userId);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) {
            throw new RuntimeException("Book not found with id: " + bookId);
        }
        if(book.getUser() != null && !book.getUser().getId().equals(userId)){
            throw new RuntimeException("Book with id: " + bookId + " is already assigned to another user.");
        }
        book.setUser(user);
        user.getBooks().add(book);
        bookRepository.save(book);
        return userMapper.toDto(userRepository.save(user));
    }

    @SchemaMapping(typeName = "User", field = "books")
    public CompletableFuture<List<Book>> books(UserDto userDto,
                                               DataLoader<Long, List<Book>> booksDataLoader) {
        return booksDataLoader.load(userDto.getId());
    }

    @QueryMapping
    public List<Object> search(@Argument String query) {
        System.out.println("Searching for query: " + query);
        List<Object> results = new ArrayList<>();

        userRepository.findAll().stream().filter(u -> u.getName().toLowerCase().contains(query.toLowerCase())).forEach(results::add);
        bookRepository.findAll().stream().filter(b -> b.getName().toLowerCase().contains(query.toLowerCase())).forEach(results::add);
        return results;
    }
}
