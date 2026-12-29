package com.pranjal.day50;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final Map<Long, Item> items = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @GetMapping
    public Collection<Item> all() {
        return items.values();
    }

    @GetMapping("/{id}")
    public Item one(@PathVariable Long id) {
        Item item = items.get(id);
        if (item == null) throw new ItemNotFoundException(id);
        return item;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Item create(@Valid @RequestBody ItemRequest req) {
        Item item = new Item(ids.incrementAndGet(), req.name(), req.price());
        items.put(item.id(), item);
        return item;
    }

    @PutMapping("/{id}")
    public Item update(@PathVariable Long id, @Valid @RequestBody ItemRequest req) {
        one(id);
        Item item = new Item(id, req.name(), req.price());
        items.put(id, item);
        return item;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        one(id);
        items.remove(id);
    }
}
