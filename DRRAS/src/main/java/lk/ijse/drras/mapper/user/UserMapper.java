package lk.ijse.drras.mapper.user;

import lk.ijse.drras.dto.user.UserInternalDTO;
import lk.ijse.drras.dto.user.UserCreateDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.dto.user.UserResponseDTO;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // RequestDTO >>>> Entity
    public User toEntity(UserCreateDTO dto) {
        User user = new User();

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setRole(dto.getRole());
        user.setActive(true);

        return user;
    }

    // Entity >>>> ResponseDTO
    public UserResponseDTO toResponse(User user) {
        UserResponseDTO dto = new UserResponseDTO();

        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.getActive());

        return dto;
    }

    // Entity >>>> UserInternalDTO
    public UserInternalDTO toDTO(User user) {
        UserInternalDTO dto = new UserInternalDTO();

        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPassword(user.getPassword());
        dto.setRole(user.getRole());
        dto.setActive(user.getActive());

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(User user, UserUpdateDTO dto) {

        if (dto.getUsername() != null) {
            user.setUsername(dto.getUsername());
        }

        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }

        if (dto.getPassword() != null) {
            user.setPassword(dto.getPassword());
        }

        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }

        if (dto.getActive() != null) {
            user.setActive(dto.getActive());
        }
    }
}