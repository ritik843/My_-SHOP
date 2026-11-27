package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.example.backend.model.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findBySchoolIdOrderByItemNameAsc(Long schoolId);

    @Modifying
    @Query("DELETE FROM Item i WHERE i.school.id = :schoolId")
    void deleteBySchoolId(Long schoolId);

}
