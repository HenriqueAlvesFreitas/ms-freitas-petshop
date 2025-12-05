package br.com.freitas_petshop.dtos.mappers;

import br.com.freitas_petshop.domain.User;
import br.com.freitas_petshop.domain.valueObjects.Email;
import br.com.freitas_petshop.domain.valueObjects.EmailConverter;
import br.com.freitas_petshop.domain.valueObjects.Phone;
import br.com.freitas_petshop.domain.valueObjects.PhoneConverter;
import br.com.freitas_petshop.dtos.request.UserDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(UserDTO dto);

//    UserResponseDTO toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(UserDTO dto, @MappingTarget User user);

    default Email mapEmail(String value) {
        return new EmailConverter().convertToEntityAttribute(value);

    }

    default Phone mapPhone(String value) {
        return new PhoneConverter().convertToEntityAttribute(value);

    }

}
