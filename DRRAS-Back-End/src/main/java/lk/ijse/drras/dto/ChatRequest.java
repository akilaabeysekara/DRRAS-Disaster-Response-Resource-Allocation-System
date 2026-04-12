package lk.ijse.drras.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class ChatRequest {

    private String message;

    private List<Map<String,String>> history;

    private Object context;

}