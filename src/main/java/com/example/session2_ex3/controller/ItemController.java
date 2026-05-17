package com.example.session2_ex3.controller;

import com.example.session2_ex3.model.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final List<Item> items = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ItemController() {
        items.add(new Item(nextId.getAndIncrement(), "Sữa tươi TH True Milk", 150));
        items.add(new Item(nextId.getAndIncrement(), "Bánh mì gối", 50));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getItemById(@PathVariable Long id) {
        Optional<Item> itemOpt = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (itemOpt.isPresent()) {
            return new ResponseEntity<>(itemOpt.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @PostMapping
    public ResponseEntity<Item> createItem(@RequestBody Item item) {
        item.setId(nextId.getAndIncrement());
        items.add(item);
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @RequestBody Item itemDetails) {
        Optional<Item> itemOpt = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (itemOpt.isPresent()) {
            Item existingItem = itemOpt.get();
            existingItem.setName(itemDetails.getName());
            existingItem.setQuantity(itemDetails.getQuantity());
            return new ResponseEntity<>(existingItem, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        Optional<Item> itemOpt = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (itemOpt.isPresent()) {
            items.remove(itemOpt.get());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}