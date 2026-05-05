package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.UserDTO;
import lk.ijse.drras.service.UserService;
import lk.ijse.drras.util.APIResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasAuthority(\"ADMIN\")")
@CrossOrigin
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
            @PathVariable String id,
            @Valid @RequestBody UserDTO dto) {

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
    public ResponseEntity<APIResponse<UserDTO>> getUserById(@PathVariable String id) {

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
    public ResponseEntity<APIResponse<Object>> deleteUser(@PathVariable String id) {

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