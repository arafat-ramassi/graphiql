package be.arafat.ghaphiqll;
import be.arafat.ghaphiqll.entities.Book;
import be.arafat.ghaphiqll.entities.User;
import be.arafat.ghaphiqll.repositories.BookRepository;
import be.arafat.ghaphiqll.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;

@SpringBootApplication
public class GhaphiqllApplication {

	public static void main(String[] args) {
		SpringApplication.run(GhaphiqllApplication.class, args);
	}

	@Bean
	CommandLineRunner start(UserRepository userRepository, BookRepository bookRepository) {
		return args -> {
			for (int i = 1; i <= 20; i++) {
				User user = new User("User " + i);
				user.setBooks(new ArrayList<>());
				userRepository.save(user);

				for (int j = 1; j <= 3; j++) {
					Book book = new Book("Book " + j + " of User " + i, "Publisher " + i, user);
					bookRepository.save(book);
				}
			}
		};
	}

}
