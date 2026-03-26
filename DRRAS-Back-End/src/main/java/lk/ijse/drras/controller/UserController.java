package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.response.APIResponse;
import lk.ijse.drras.dto.user.request.UserRequestDTO;
import lk.ijse.drras.dto.user.request.UserUpdateDTO;
import lk.ijse.drras.dto.user.response.UserResponseDTO;
import lk.ijse.drras.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // CREATE USER
    @PostMapping
    public APIResponse<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO dto) {

        UserResponseDTO user = userService.createUser(dto);

        return new APIResponse<>(
                201,
                "User created successfully",
                user
        );
    }

    // UPDATE USER
    @PutMapping("/{id}")
    public APIResponse<UserResponseDTO> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateDTO dto) {

        UserResponseDTO user = userService.updateUser(id, dto);

        return new APIResponse<>(
                200,
                "User updated successfully",
                user
        );
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public APIResponse<UserResponseDTO> getUserById(
            @PathVariable String id) {

        UserResponseDTO user = userService.getUserById(id);

        return new APIResponse<>(
                200,
                "User retrieved successfully",
                user
        );
    }

    // GET ALL USERS
    @GetMapping
    public APIResponse<List<UserResponseDTO>> getAllUsers() {

        List<UserResponseDTO> users = userService.getAllUsers();

        return new APIResponse<>(
                200,
                "Users retrieved successfully",
                users
        );
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public APIResponse<Void> deleteUser(
            @PathVariable String id) {

        userService.deleteUser(id);

        return new APIResponse<>(
                200,
                "User deleted successfully",
                null
        );
    }
}