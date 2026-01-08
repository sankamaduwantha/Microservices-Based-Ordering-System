package org.example.inventorydepartment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Dto {
    private int id;
    private int itemId;
    private int productId;
    private int quantity;
}
