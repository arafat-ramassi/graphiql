package be.arafat.ghaphiqll.mappers;
import be.arafat.ghaphiqll.dto.BookDto;
import be.arafat.ghaphiqll.entities.Book;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {
    BookDto toDto(Book book);
    Book toEntity(BookDto bookDto);
}
