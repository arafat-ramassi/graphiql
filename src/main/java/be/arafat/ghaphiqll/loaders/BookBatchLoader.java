package be.arafat.ghaphiqll.loaders;

import be.arafat.ghaphiqll.entities.Book;
import be.arafat.ghaphiqll.repositories.BookRepository;
import org.springframework.graphql.execution.BatchLoaderRegistry;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class BookBatchLoader implements GenericBatchLoader<Long, List> {

    private final BookRepository bookRepository;

    public BookBatchLoader(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public String getName() {
        return "booksDataLoader";
    }

    @Override
    public Class<Long> getKeyType() {
        return Long.class;
    }

    @Override
    public Class<List> getValueType() {
        return List.class;
    }

    @Override
    public void register(BatchLoaderRegistry registry) {
        registry.forTypePair(getKeyType(), getValueType())
                .withName(getName())
                .registerBatchLoader((userIds, env) -> {
                    return Mono.fromCallable(() -> {
                        List<Book> books = bookRepository.findByUserIdIn(userIds);
                        Map<Long, List<Book>> booksByUser = books.stream()
                                .collect(Collectors.groupingBy(book -> book.getUser().getId()));
                        return userIds.stream()
                                .map(userId -> booksByUser.getOrDefault(userId, List.of()))
                                .toList();
                    }).flatMapMany(Flux::fromIterable);
                });
    }
}
