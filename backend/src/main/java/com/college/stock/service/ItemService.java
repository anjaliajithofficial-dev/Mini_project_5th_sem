package com.college.stock.service;

import com.college.stock.dto.ItemDto;
import com.college.stock.entity.*;
import com.college.stock.enums.*;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.ItemCodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ItemService {
    private final ItemRepository itemRepo;
    private final CategoryRepository categoryRepo;
    private final StockService stockService;
    private final ItemCodeGenerator codeGen;
    private final CurrentUser currentUser;

    public ItemService(ItemRepository itemRepo, CategoryRepository categoryRepo,
            StockService stockService, ItemCodeGenerator codeGen,
            CurrentUser currentUser) {
        this.itemRepo = itemRepo;
        this.categoryRepo = categoryRepo;
        this.stockService = stockService;
        this.codeGen = codeGen;
        this.currentUser = currentUser;
    }

    public List<Item> findAll() {
        return itemRepo.findAll();
    }

    @Transactional
    public Item create(ItemDto dto) {
        Category cat = categoryRepo.findById(dto.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Item item = new Item();
        item.setItemCode(dto.itemCode() != null && !dto.itemCode().isBlank()
                ? dto.itemCode()
                : codeGen.generate(cat, (int) itemRepo.count()));
        item.setItemName(dto.itemName());
        item.setCategory(cat);
        item.setQuantity(BigDecimal.ZERO);
        item.setUnit(dto.unit() == null || dto.unit().isBlank() ? "Nos" : dto.unit());
        item.setUnitPrice(dto.unitPrice() == null ? BigDecimal.ZERO : dto.unitPrice());
        item.setMinimumStock(dto.minimumStock() == null ? BigDecimal.ZERO : dto.minimumStock());
        item.setStorageLocation(dto.storageLocation());
        item.setDescription(dto.description());
        item.setCreatedBy(currentUser.get());
        item = itemRepo.save(item);
        if (dto.quantity() != null && dto.quantity().signum() > 0) {
            stockService.record(item.getId(), TxnType.INWARD, dto.quantity(), "Opening stock", null);
        }
        return item;
    }
}