package com.example.backend.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.backend.model.Item;
import com.example.backend.model.Role;
import com.example.backend.model.School;
import com.example.backend.model.Stock;
import com.example.backend.model.UniformSize;
import com.example.backend.model.User;
import com.example.backend.repository.ItemRepository;
import com.example.backend.repository.SchoolRepository;
import com.example.backend.repository.StockRepository;
import com.example.backend.repository.UniformSizeRepository;
import com.example.backend.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository, SchoolRepository schoolRepository, ItemRepository itemRepository,
                               UniformSizeRepository uniformSizeRepository, StockRepository stockRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("admin", "admin", Role.ADMIN));
                userRepository.save(new User("emp", "emp", Role.EMPLOYEE));
            }

            if (schoolRepository.count() == 0) {
                School schoolA = schoolRepository.save(new School("Green Valley School"));
                School schoolB = schoolRepository.save(new School("Sunrise Public School"));

                Item shirtA = itemRepository.save(new Item("Shirt", schoolA));
                Item pantA = itemRepository.save(new Item("Pant", schoolA));
                Item skirtB = itemRepository.save(new Item("Skirt", schoolB));
                Item tshirtB = itemRepository.save(new Item("Sports T-Shirt", schoolB));

                UniformSize shirtAS = uniformSizeRepository.save(new UniformSize("S", new BigDecimal("450.00"), shirtA));
                UniformSize shirtAM = uniformSizeRepository.save(new UniformSize("M", new BigDecimal("470.00"), shirtA));
                UniformSize pantA30 = uniformSizeRepository.save(new UniformSize("30", new BigDecimal("520.00"), pantA));
                UniformSize skirtBM = uniformSizeRepository.save(new UniformSize("M", new BigDecimal("510.00"), skirtB));
                UniformSize tshirtBL = uniformSizeRepository.save(new UniformSize("L", new BigDecimal("430.00"), tshirtB));

                stockRepository.save(new Stock(schoolA, shirtA, shirtAS, 20));
                stockRepository.save(new Stock(schoolA, shirtA, shirtAM, 12));
                stockRepository.save(new Stock(schoolA, pantA, pantA30, 8));
                stockRepository.save(new Stock(schoolB, skirtB, skirtBM, 5));
                stockRepository.save(new Stock(schoolB, tshirtB, tshirtBL, 15));
            }
        };
    }
}
