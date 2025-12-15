package com.example.inventoryservice.Entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;


@Entity
@Data
public class Inventory {

    @Id
    private String itemName;

    private int quantity;

    public Inventory() {
    }

    public Inventory(String itemName, int quantity) {
        this.itemName = itemName;
        this.quantity = quantity;
    }
}
