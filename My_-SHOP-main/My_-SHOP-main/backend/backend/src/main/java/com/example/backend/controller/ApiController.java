package com.example.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.service.ItemService;
import com.example.backend.service.StockService;
import com.example.backend.service.UniformSizeService;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ItemService itemService;
    private final UniformSizeService uniformSizeService;
    private final StockService stockService;

    public ApiController(ItemService itemService, UniformSizeService uniformSizeService, StockService stockService) {
        this.itemService = itemService;
        this.uniformSizeService = uniformSizeService;
        this.stockService = stockService;
    }

    @GetMapping("/schools/{schoolId}/items")
    public List<OptionResponse> itemsBySchool(@PathVariable Long schoolId) {
        return itemService.findBySchoolId(schoolId)
                .stream()
                .map(item -> new OptionResponse(item.getId(), item.getItemName()))
                .toList();
    }

    @GetMapping("/items/{itemId}/sizes")
    public List<SizeOptionResponse> sizesByItem(@PathVariable Long itemId) {
        return uniformSizeService.findByItemId(itemId)
                .stream()
                .map(size -> {
                    var stock = stockService.findBySchoolItemSize(
                            size.getItem().getSchool().getId(),
                            size.getItem().getId(),
                            size.getId()
                    );
                    int availableStock = stock != null && stock.getQuantity() != null ? stock.getQuantity() : 0;
                    return new SizeOptionResponse(size.getId(), size.getSizeValue(), size.getPrice(), availableStock);
                })
                .toList();
    }

    public record OptionResponse(Long id, String name) {
    }

    public record SizeOptionResponse(Long id, String sizeValue, java.math.BigDecimal price, Integer stock) {
    }
}
