package com.college.stock.controller;

<<<<<<< HEAD
import com.college.stock.dto.DecisionDto;
import com.college.stock.entity.Request;
import com.college.stock.entity.StockTransaction;
import com.college.stock.enums.TxnType;
import com.college.stock.repository.RequestRepository;
import com.college.stock.repository.RequestItemRepository;
import com.college.stock.security.CurrentUser;
import com.college.stock.repository.StockTransactionRepository;
import com.college.stock.repository.ItemRepository;
import com.college.stock.repository.DepartmentRepository;
import com.college.stock.service.ApprovalService;
import com.college.stock.service.ConsolidationService;
import com.college.stock.service.StockService;
import com.college.stock.service.AllocationService;
import com.college.stock.dto.AllocationDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ietw")
@PreAuthorize("hasAnyRole('IETW','GSSSR')")
public class IetwController {
    private final RequestRepository requests;
    private final ConsolidationService consolidation;
    private final ApprovalService approvals;
    private final StockService stock;
    private final StockTransactionRepository transactions;
    private final AllocationService allocation;
    private final ItemRepository items;
    private final com.college.stock.repository.CategoryRepository categoryRepository;
    private final DepartmentRepository departments;
    private final RequestItemRepository requestItems;
    private final CurrentUser currentUser;

    public IetwController(RequestRepository requests, ConsolidationService consolidation, ApprovalService approvals,
            StockService stock, StockTransactionRepository transactions, AllocationService allocation, ItemRepository items, com.college.stock.repository.CategoryRepository categoryRepository, DepartmentRepository departments, RequestItemRepository requestItems, CurrentUser currentUser) {
        this.requests = requests; this.consolidation = consolidation; this.approvals = approvals;
        this.stock = stock; this.transactions = transactions;
        this.allocation = allocation;
        this.items = items;
        this.categoryRepository = categoryRepository;
        this.departments = departments;
        this.requestItems=requestItems;
        this.currentUser=currentUser;
    }

    @GetMapping("/pending") public List<Request> pending() { return requests.findDetailedPendingDepartmentRequests(); }
    @GetMapping("/requests/{id}") public Request request(@PathVariable Integer id){return requests.findDetailedById(id).orElseThrow(()->new com.college.stock.exception.NotFoundException("Request not found"));}
    @GetMapping("/consolidated/{id}/sources") @PreAuthorize("hasAnyRole('IETW','GSSSR')")
    public List<Request> sources(@PathVariable Integer id){Request merged=requests.findById(id).orElseThrow(()->new com.college.stock.exception.NotFoundException("Request not found"));if(merged.getSourceRequestIds()==null)return List.of();return java.util.Arrays.stream(merged.getSourceRequestIds().split(",")).map(Integer::valueOf).map(sourceId->requests.findDetailedById(sourceId).orElseThrow(()->new com.college.stock.exception.NotFoundException("Source request not found"))).toList();}
    @GetMapping("/items") public List<com.college.stock.entity.Item> items(){return items.findByStatus(com.college.stock.enums.ItemStatus.ACTIVE);}
    @PostMapping("/consolidate") public Request consolidate(@RequestBody(required=false) Map<String,String> body) {
        return consolidation.consolidateAll(body == null ? null : body.get("remarks"));
    }
    @GetMapping("/approvals") @PreAuthorize("hasRole('GSSSR')")
    public List<Request> approvalsQueue() { return requests.findDetailedByStatus(com.college.stock.enums.RequestStatus.CONSOLIDATED_BY_IETW); }
    @PostMapping("/approvals/{id}") @PreAuthorize("hasRole('GSSSR')")
    public ResponseEntity<Void> decide(@PathVariable Integer id, @RequestBody DecisionDto decision) {
        approvals.decide(id, decision); return ResponseEntity.noContent().build();
    }
    @GetMapping("/distribution") public List<Request> distributionQueue() {
        var approved = new java.util.ArrayList<Request>(requests.findDetailedByStatus(com.college.stock.enums.RequestStatus.APPROVED_BY_GSSSR));
        approved.addAll(requests.findDetailedByStatus(com.college.stock.enums.RequestStatus.PARTIALLY_APPROVED_BY_GSSSR));
        approved.addAll(requests.findDetailedByStatus(com.college.stock.enums.RequestStatus.PARTIALLY_ISSUED));
        return approved;
    }
    @PostMapping("/distribution/{id}") public ResponseEntity<Void> distribute(@PathVariable Integer id, @RequestBody AllocationDto dto) {
        allocation.issue(id, dto); return ResponseEntity.noContent().build();
    }
    @PostMapping("/transactions") @PreAuthorize("hasAnyRole('IETW','GSSSR')")
    public ResponseEntity<Void> transaction(@RequestBody TransactionInput input) {
        var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if(input.type()==TxnType.ADJUSTMENT&&!auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_GSSSR")))
            throw new org.springframework.security.access.AccessDeniedException("Only GSSSR may record adjustments");
        if (input.type() == TxnType.OUTWARD && !auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_GSSSR")))
            throw new org.springframework.security.access.AccessDeniedException("Only GSSSR may record OUTWARD transactions");
        stock.record(input.itemId(), input.type(), input.quantity(), input.remarks(), null);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/transactions") public List<StockTransaction> transactions() { return transactions.findTop300ByOrderByCreatedAtDesc(); }
    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/recommendations/{requestItemId}") public ResponseEntity<Void> recommend(@PathVariable Integer requestItemId,@RequestBody QuantityInput input){var line=requestItems.findDetailedById(requestItemId).orElseThrow(()->new com.college.stock.exception.NotFoundException("Request item not found"));if(line.getRequest().getStatus()!=com.college.stock.enums.RequestStatus.PENDING_IETW)throw new com.college.stock.exception.InvalidRequestStateException("Request already processed");if(input.quantity()==null||input.quantity()<0||input.quantity()>line.getRequestedQuantity().intValue())throw new IllegalArgumentException("Recommendation must be from zero to requested quantity");line.setIetwRecommendedQty(BigDecimal.valueOf(input.quantity()));requestItems.save(line);return ResponseEntity.noContent().build();}
    public record QuantityInput(Integer quantity){}
    @GetMapping("/categories") public List<com.college.stock.entity.Category> categories(){return categoryRepository.findAll();}
    @GetMapping("/departments") public List<com.college.stock.entity.Department> departments(){return departments.findAll().stream().filter(d->!"ADMIN".equals(d.getCode())).toList();}
    public record TransactionInput(Integer itemId, TxnType type, BigDecimal quantity, String remarks) {}
}
=======
import com.college.stock.dto.ConsolidateRequest;
import com.college.stock.entity.Request;
import com.college.stock.service.ConsolidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ietw")
public class IetwController {
    private final ConsolidationService consolidationService;

    public IetwController(ConsolidationService consolidationService) {
        this.consolidationService = consolidationService;
    }

    @PostMapping("/consolidate")
    public ResponseEntity<Request> consolidateAll(@RequestBody ConsolidateRequest req) {
        return ResponseEntity.ok(consolidationService.consolidateAll(req.remarks()));
    }
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
