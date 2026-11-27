package com.example.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.exception.AppException;
import com.example.backend.model.Item;
import com.example.backend.model.UniformSize;
import com.example.backend.repository.StockRepository;
import com.example.backend.repository.UniformSizeRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UniformSizeService {

    private final UniformSizeRepository uniformSizeRepository;
    private final ItemService itemService;
    private final StockRepository stockRepository;

    public UniformSizeService(UniformSizeRepository uniformSizeRepository, ItemService itemService, StockRepository stockRepository) {
        this.uniformSizeRepository = uniformSizeRepository;
        this.itemService = itemService;
        this.stockRepository = stockRepository;
    }

    public List<UniformSize> findAll() {
        return uniformSizeRepository.findAll();
    }

    public List<UniformSize> findByItemId(Long itemId) {
        return uniformSizeRepository.findByItemIdOrderBySizeValueAsc(itemId);
    }

    public UniformSize findById(Long id) {
        return uniformSizeRepository.findById(id)
                .orElseThrow(() -> new AppException("Size not found."));
    }

    public UniformSize create(Long itemId, String sizeValue, BigDecimal price) {
        Item item = itemService.findById(itemId);
        return uniformSizeRepository.save(new UniformSize(sizeValue.trim(), price, item));
    }

    public UniformSize update(Long id, Long itemId, String sizeValue, BigDecimal price) {
        UniformSize size = findById(id);
        Item item = itemService.findById(itemId);
        size.setItem(item);
        size.setSizeValue(sizeValue.trim());
        size.setPrice(price);
        return uniformSizeRepository.save(size);
    }

    @Transactional
    public void delete(Long id) {
        stockRepository.deleteBySizeId(id);
        uniformSizeRepository.deleteById(id);
    }
}
