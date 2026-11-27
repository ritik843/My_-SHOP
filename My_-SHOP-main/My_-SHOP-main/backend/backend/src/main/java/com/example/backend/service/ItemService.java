package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.exception.AppException;
import com.example.backend.model.Item;
import com.example.backend.model.School;
import com.example.backend.repository.ItemRepository;
import com.example.backend.repository.StockRepository;
import com.example.backend.repository.UniformSizeRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final SchoolService schoolService;
    private final StockRepository stockRepository;
    private final UniformSizeRepository uniformSizeRepository;

    public ItemService(ItemRepository itemRepository, SchoolService schoolService, StockRepository stockRepository, UniformSizeRepository uniformSizeRepository) {
        this.itemRepository = itemRepository;
        this.schoolService = schoolService;
        this.stockRepository = stockRepository;
        this.uniformSizeRepository = uniformSizeRepository;
    }

    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    public List<Item> findBySchoolId(Long schoolId) {
        return itemRepository.findBySchoolIdOrderByItemNameAsc(schoolId);
    }

    public Item findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new AppException("Item not found."));
    }

    public Item create(Long schoolId, String itemName) {
        School school = schoolService.findById(schoolId);
        return itemRepository.save(new Item(itemName.trim(), school));
    }

    public Item update(Long id, Long schoolId, String itemName) {
        Item item = findById(id);
        School school = schoolService.findById(schoolId);
        item.setItemName(itemName.trim());
        item.setSchool(school);
        return itemRepository.save(item);
    }


    @Transactional
    public void delete(Long id) {
        try {
            stockRepository.deleteByItemId(id);
            uniformSizeRepository.deleteByItemId(id);
            itemRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Cannot delete item. It is used somewhere.");
        }
    }
}