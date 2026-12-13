package com.college.stock.controller;

import com.college.stock.dto.NewRequestDto;
import com.college.stock.entity.Request;
<<<<<<< HEAD
import com.college.stock.security.CurrentUser;
import com.college.stock.service.RequestService;
import com.college.stock.repository.DepartmentInventoryRepository;
import com.college.stock.entity.DepartmentInventory;
import org.springframework.security.access.prepost.PreAuthorize;
=======
import com.college.stock.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/department")
<<<<<<< HEAD
@PreAuthorize("hasRole('DEPARTMENT')")
public class DepartmentController {
    private final RequestService service; private final CurrentUser current; private final DepartmentInventoryRepository inventory; private final com.college.stock.repository.ItemRepository itemRepo;
    public DepartmentController(RequestService service, CurrentUser current, DepartmentInventoryRepository inventory,com.college.stock.repository.ItemRepository itemRepo) { this.service=service; this.current=current; this.inventory=inventory;this.itemRepo=itemRepo; }
    @PostMapping("/requests") public Request create(@RequestBody NewRequestDto dto) { return service.create(dto); }
    @GetMapping("/requests") public List<Request> history() { return service.forDepartment(current.get().getDepartment().getId()); }
    @GetMapping("/requests/{id}") public Request request(@PathVariable Integer id) { return service.findForDepartment(id,current.get().getDepartment().getId()); }
    @GetMapping("/items") public List<com.college.stock.entity.Item> activeItems(){return itemRepo.findByStatus(com.college.stock.enums.ItemStatus.ACTIVE);}
    @GetMapping("/inventory") public List<DepartmentInventory> myInventory(){return inventory.findByDepartmentId(current.get().getDepartment().getId());}
}
=======
public class DepartmentController {
    private final RequestService requestService;

    public DepartmentController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping("/requests")
    public ResponseEntity<Request> create(@Valid @RequestBody NewRequestDto dto) {
        return ResponseEntity.ok(requestService.create(dto));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<Request>> list() {
        return ResponseEntity.ok(requestService.listForDepartment());
    }
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
