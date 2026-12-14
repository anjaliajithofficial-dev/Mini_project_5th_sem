// src/main/java/com/college/stock/service/ItemService.java
package com.college.stock.service;

import com.college.stock.entity.Category;
import com.college.stock.entity.Item;
import com.college.stock.entity.enums.ItemStatus;
import com.college.stock.repo.CategoryRepository;
import com.college.stock.repo.ItemRepository;
import com.college.stock.toc.TocEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class ItemService {

    private final ItemRepository items;
    private final CategoryRepository categories;
    private final TocEventPublisher toc;

    public ItemService(ItemRepository items, CategoryRepository categories, TocEventPublisher toc) {
        this.items = items;
        this.categories = categories;
        this.toc = toc;
    }

    public List<Item> activeItems() {
        return items.findByStatus(ItemStatus.ACTIVE);
    }

    @Transactional
    public Item create(String name, Long categoryId, int qty, int min,
                       BigDecimal price, String unit, String location) {
        Category cat = categories.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        String code = generateCode(cat.getName());
        Item item = Item.builder()
                .itemCode(code)
                .name(name)
                .category(cat)
                .quantity(qty)
                .minimumStock(min)
                .price(price)
                .unit(unit)
                .location(location)
                .status(ItemStatus.ACTIVE)
                .build();

        item = items.save(item);

        toc.publish("ITEM_CREATED", "Item", item.getId(),
                Map.of("itemCode", code, "name", name, "qty", qty));

        return item;
    }

    @Transactional
    public void archive(Long id) {
        Item item = items.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
        item.setStatus(ItemStatus.ARCHIVED);
        items.save(item);
    }

    private synchronized String generateCode(String categoryName) {
        String prefix = categoryName.replaceAll("[^A-Za-z]", "").toUpperCase();
        prefix = (prefix + "XXX").substring(0, 3);

        int n = 1;
        String code;
        do {
            code = String.format("%s-%03d", prefix, n++);
        } while (items.existsByItemCode(code));
        return code;
    }
}