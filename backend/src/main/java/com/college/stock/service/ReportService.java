package com.college.stock.service;

import com.college.stock.entity.Item;
import com.college.stock.entity.Request;
import com.college.stock.repository.ItemRepository;
import com.college.stock.repository.RequestRepository;
import com.college.stock.util.ExcelExporter;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {
    private final ItemRepository itemRepo;
    private final RequestRepository requestRepo;
    private final ExcelExporter excel;

    public ReportService(ItemRepository itemRepo, RequestRepository requestRepo,
            ExcelExporter excel) {
        this.itemRepo = itemRepo;
        this.requestRepo = requestRepo;
        this.excel = excel;
    }

    public byte[] stockCsv() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "Code", "Name", "Qty", "Unit", "Price", "Min", "Location" });
        for (Item i : itemRepo.findAll()) {
            rows.add(new String[] {
                    i.getItemCode(), i.getItemName(), String.valueOf(i.getQuantity()),
                    i.getUnit(), String.valueOf(i.getUnitPrice()),
                    String.valueOf(i.getMinimumStock()),
                    i.getStorageLocation() == null ? "" : i.getStorageLocation()
            });
        }
        return excel.toCsv(rows);
    }

    public byte[] requestsCsv() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] { "RequestNo", "Dept", "Status", "Purpose", "Created" });
        for (Request r : requestRepo.findAll()) {
            rows.add(new String[] {
                    r.getRequestNo(),
                    r.getDepartment() == null ? "" : r.getDepartment().getName(),
                    r.getStatus().name(), r.getPurpose(),
                    String.valueOf(r.getCreatedAt())
            });
        }
        return excel.toCsv(rows);
    }
}