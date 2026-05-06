package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend.model.Item;
import com.example.backend.model.School;
import com.example.backend.model.Stock;
import com.example.backend.model.UniformSize;
import com.example.backend.repository.StockRepository;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final SchoolService schoolService;
    private final ItemService itemService;
    private final UniformSizeService uniformSizeService;

    public StockService(StockRepository stockRepository, SchoolService schoolService, ItemService itemService,
                        UniformSizeService uniformSizeService) {
        this.stockRepository = stockRepository;
        this.schoolService = schoolService;
        this.itemService = itemService;
        this.uniformSizeService = uniformSizeService;
    }

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public List<Stock> findLowStock(int threshold) {
        return stockRepository.findByQuantityLessThanOrderByQuantityAsc(threshold);
    }

    public Stock findBySchoolItemSize(Long schoolId, Long itemId, Long sizeId) {
        return stockRepository.findBySchoolIdAndItemIdAndSizeId(schoolId, itemId, sizeId).orElse(null);
    }

    @Transactional
    public Stock upsert(Long schoolId, Long itemId, Long sizeId, Integer quantity) {
        Stock stock = findBySchoolItemSize(schoolId, itemId, sizeId);
        if (stock == null) {
            School school = schoolService.findById(schoolId);
            Item item = itemService.findById(itemId);
            UniformSize size = uniformSizeService.findById(sizeId);
            stock = new Stock(school, item, size, quantity);
        } else {
            stock.setQuantity(quantity);
        }
        return stockRepository.save(stock);
    }
}
