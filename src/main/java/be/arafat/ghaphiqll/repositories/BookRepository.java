package be.arafat.ghaphiqll.repositories;

import be.arafat.ghaphiqll.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    public List<Book> findByUserIdIn(List<Long> userIds);

}
