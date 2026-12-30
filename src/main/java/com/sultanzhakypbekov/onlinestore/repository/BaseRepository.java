package com.sultanzhakypbekov.onlinestore.repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class BaseRepository<T extends Identifiable>{
    private final Map<Integer, T> items = new HashMap<>();

    @Override
    public String toString() {
        return "BaseRepository{" +
                "items=" + items +
                '}';
    }

    public boolean save(T item) {

        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }

        return items.putIfAbsent(item.getId(), item) == null;
    }

    public T findById(int id) {
        return items.get(id);
    }

    public Collection<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public boolean deleteById(int id) {
        return items.remove(id) != null;
    }

    public boolean existsById(int id) {
        return items.containsKey(id);
    }

}
