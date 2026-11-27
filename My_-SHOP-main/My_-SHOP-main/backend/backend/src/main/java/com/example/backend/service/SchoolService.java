package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.exception.AppException;
import com.example.backend.model.School;
import com.example.backend.repository.SchoolRepository;
import com.example.backend.repository.ItemRepository;
import com.example.backend.repository.StockRepository;
import com.example.backend.repository.UniformSizeRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final ItemRepository itemRepository;
    private final StockRepository stockRepository;
    private final UniformSizeRepository uniformSizeRepository;

    public SchoolService(SchoolRepository schoolRepository, ItemRepository itemRepository, StockRepository stockRepository, UniformSizeRepository uniformSizeRepository) {
        this.schoolRepository = schoolRepository;
        this.itemRepository = itemRepository;
        this.stockRepository = stockRepository;
        this.uniformSizeRepository = uniformSizeRepository;
    }

    public List<School> findAll() {
        return schoolRepository.findAll().stream()
                .sorted((a, b) -> a.getSchoolName().compareToIgnoreCase(b.getSchoolName()))
                .toList();
    }

    public School findById(Long id) {
        return schoolRepository.findById(id)
                .orElseThrow(() -> new AppException("School not found."));
    }

    public School create(String schoolName) {
        return schoolRepository.save(new School(schoolName.trim()));
    }

    public School update(Long id, String schoolName) {
        School school = findById(id);
        school.setSchoolName(schoolName.trim());
        return schoolRepository.save(school);
    }

    @Transactional
    public void delete(Long id) {
        stockRepository.deleteBySchoolId(id);
        uniformSizeRepository.deleteBySchoolId(id);
        itemRepository.deleteBySchoolId(id);
        schoolRepository.deleteById(id);
    }
}
