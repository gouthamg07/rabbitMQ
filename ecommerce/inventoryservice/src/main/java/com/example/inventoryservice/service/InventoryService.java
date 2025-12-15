package com.example.inventoryservice.service;


import com.example.inventoryservice.Entity.Inventory;
import com.example.inventoryservice.OrderCreatedEvent;
import com.example.inventoryservice.Repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository repo;

    public InventoryService(InventoryRepository repo) {
        this.repo = repo;
    }

    public boolean reduceStock(List<OrderCreatedEvent.OrderItem> items) {
        // Check if stock is available for ALL items
        for (OrderCreatedEvent.OrderItem item : items) {
            Optional<Inventory> invOpt = repo.findById(item.getProductId());

            if (invOpt.isEmpty()) {
                System.out.println("item not found: " + item.getProductId());
                return false; // reject
            }

            Inventory inv = invOpt.get();
            if (inv.getQuantity() < item.getQty()) {
                System.out.println("Not enough stock for item " + item.getProductId());
                return false; // reject
            }
        }

        // If OK → reduce stock
        for (OrderCreatedEvent.OrderItem item : items) {
            Inventory inv = repo.findById(item.getProductId()).get();
            inv.setQuantity(inv.getQuantity() - item.getQty());
            repo.save(inv);
        }
        return true;
    }
}
