package lk.ijse.drras.controller.user;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.service.user.UserService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //Create user
    @PostMapping
    public ResponseEntity<APIResponse<UserDTO>> createUser(@Valid @RequestBody UserDTO dto) {

        UserDTO createdUser = userService.createUser(dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "User created successfully",
                        createdUser
                )
        );
    }

    //Update user
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<UserDTO>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateDTO dto) {

        UserDTO updatedUser = userService.updateUser(id, dto);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "User updated successfully",
                        updatedUser
                )
        );
    }

    //Get user by id
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<UserDTO>> getUserById(@PathVariable UUID id) {

        UserDTO user = userService.getUserById(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "User retrieved successfully",
                        user
                )
        );
    }

    //Get all users
    @GetMapping
    public ResponseEntity<APIResponse<List<UserDTO>>> getAllUsers() {

        List<UserDTO> users = userService.getAllUsers();

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "Users retrieved successfully",
                        users
                )
        );
    }

    //Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Object>> deleteUser(@PathVariable UUID id) {

        userService.deleteUser(id);

        return ResponseEntity.ok(
                new APIResponse<>(
                        HttpStatus.OK.value(),
                        "User deleted successfully",
                        null
                )
        );
    }
}