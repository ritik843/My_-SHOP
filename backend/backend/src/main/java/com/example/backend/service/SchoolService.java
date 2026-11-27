package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.exception.AppException;
import com.example.backend.model.School;
import com.example.backend.repository.SchoolRepository;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;

    public SchoolService(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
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

    public void delete(Long id) {
        schoolRepository.deleteById(id);
    }
}
