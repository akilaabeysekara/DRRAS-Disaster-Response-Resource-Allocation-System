package lk.ijse.drras.dto.assistant;

import lk.ijse.drras.enums.ResourceType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ShortageGroupDTO {

    private ResourceType resourceType;
    private String district;
    private int onHandQuantity;
    private int reservedQuantity;
    private int freeQuantity;
    private int openRequestCount;
    private int peopleAsking;
    private String comparison;
    private List<String> evidenceIds = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
