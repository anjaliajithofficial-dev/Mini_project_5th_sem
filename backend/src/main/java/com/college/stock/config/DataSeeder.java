// DataSeeder.java
package com.college.stock.config;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.*;
import com.college.stock.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(DepartmentRepository depts, UserRepository users,
                           CategoryRepository cats, ItemRepository items,
                           PasswordEncoder encoder) {
        return args -> {
            if (depts.count() > 0) return;   // already seeded

            Department cse = depts.save(Department.builder()
                .name("CSE").code("CSE").description("Computer Science").build());
            Department admin = depts.save(Department.builder()
                .name("ADMIN").code("ADM").description("Central stock").build());

            users.save(User.builder()
                .email("cse@college.test")
                .password(encoder.encode("Password@123"))
                .fullName("CSE Department")
                .role(Role.DEPARTMENT).status(UserStatus.ACTIVE)
                .department(cse).build());

            users.save(User.builder()
                .email("ietw@college.test")
                .password(encoder.encode("Password@123"))
                .fullName("IETW Admin")
                .role(Role.IETW).status(UserStatus.ACTIVE)
                .department(admin).build());

            users.save(User.builder()
                .email("gsssr@college.test")
                .password(encoder.encode("Password@123"))
                .fullName("GSSSR Super Admin")
                .role(Role.GSSSR).status(UserStatus.ACTIVE)
                .department(admin).build());

            Category stationery = cats.save(Category.builder()
                .name("Stationery").description("Paper, pens, etc.").build());
            Category electronics = cats.save(Category.builder()
                .name("Electronics").description("Cables, adapters").build());

            items.save(Item.builder()
                .itemCode("STA-001").name("A4 Paper Ream")
                .category(stationery).quantity(100).minimumStock(20)
                .price(new BigDecimal("250.00")).unit("ream")
                .location("Rack A1").status(ItemStatus.ACTIVE).build());
            items.save(Item.builder()
                .itemCode("STA-002").name("Blue Pen Box")
                .category(stationery).quantity(60).minimumStock(10)
                .price(new BigDecimal("120.00")).unit("box")
                .location("Rack A2").status(ItemStatus.ACTIVE).build());
            items.save(Item.builder()
                .itemCode("ELE-001").name("USB-C Cable")
                .category(electronics).quantity(40).minimumStock(5)
                .price(new BigDecimal("180.00")).unit("piece")
                .location("Rack B1").status(ItemStatus.ACTIVE).build());
        };
    }
}