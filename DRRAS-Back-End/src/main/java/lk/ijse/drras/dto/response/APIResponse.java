package lk.ijse.drras.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class APIResponse<T> {

    private int status;
    private String message;
    private T data;
}