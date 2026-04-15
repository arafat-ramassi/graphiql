package be.arafat.ghaphiqll.mappers;
import be.arafat.ghaphiqll.dto.UserDto;
import be.arafat.ghaphiqll.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(UserDto userDto);
}
