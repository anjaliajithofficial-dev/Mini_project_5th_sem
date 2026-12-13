package com.college.stock.controller;
<<<<<<< HEAD
import com.college.stock.entity.*; import com.college.stock.repository.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('GSSSR')")
public class AdminController {
 private final ItemRepository items; private final CategoryRepository categories; private final UserRepository users; private final DepartmentRepository departments; private final com.college.stock.security.CurrentUser userContext;
 private final com.college.stock.repository.ActivityLogRepository activityLogs; private final com.college.stock.repository.LoginHistoryRepository loginHistory; private final com.college.stock.repository.PdfExportLogRepository pdfLogs; private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
 private final com.college.stock.util.ItemCodeGenerator codes;
 public AdminController(ItemRepository items,CategoryRepository categories,UserRepository users,DepartmentRepository departments,com.college.stock.security.CurrentUser userContext,com.college.stock.repository.ActivityLogRepository activityLogs,com.college.stock.repository.LoginHistoryRepository loginHistory,com.college.stock.repository.PdfExportLogRepository pdfLogs,org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,com.college.stock.util.ItemCodeGenerator codes){this.items=items;this.categories=categories;this.users=users;this.departments=departments;this.userContext=userContext;this.activityLogs=activityLogs;this.loginHistory=loginHistory;this.pdfLogs=pdfLogs;this.passwordEncoder=passwordEncoder;this.codes=codes;}
 @GetMapping("/items") public List<Item> items(){return items.findByStatus(com.college.stock.enums.ItemStatus.ACTIVE);}
 @PostMapping("/items") public Item createItem(@RequestBody ItemInput input){if(input.name()==null||input.name().isBlank()||input.categoryId()==null)throw new IllegalArgumentException("Name and category are required");Item item=new Item();item.setItemName(input.name());item.setCategory(categories.findById(input.categoryId()).orElseThrow(()->new IllegalArgumentException("Category not found")));item.setItemCode(input.code()==null||input.code().isBlank()?codes.next(item.getCategory()):input.code().trim());if(items.existsByItemCode(item.getItemCode()))throw new IllegalArgumentException("Item code already exists");item.setUnit(input.unit()==null?"Nos":input.unit());item.setUnitPrice(input.price()==null?java.math.BigDecimal.ZERO:input.price());item.setMinimumStock(input.minimum()==null?java.math.BigDecimal.ZERO:input.minimum());item.setQuantity(java.math.BigDecimal.ZERO);item.setStatus(com.college.stock.enums.ItemStatus.ACTIVE);item.setStorageLocation(input.location());item.setDescription(input.description());item.setCreatedBy(userContext.get());return items.save(item);}
 @PutMapping("/items/{id}") public Item updateItem(@PathVariable Integer id,@RequestBody ItemInput input){Item item=items.findById(id).orElseThrow(()->new IllegalArgumentException("Item not found"));item.setItemName(input.name());item.setCategory(categories.findById(input.categoryId()).orElseThrow(()->new IllegalArgumentException("Category not found")));item.setUnit(input.unit());item.setUnitPrice(input.price());item.setMinimumStock(input.minimum());item.setStorageLocation(input.location());item.setDescription(input.description());return items.save(item);}
 public record ItemInput(String code,String name,Integer categoryId,String unit,java.math.BigDecimal price,java.math.BigDecimal minimum,String location,String description){}
 @DeleteMapping("/items/{id}") public void archiveItem(@PathVariable Integer id){Item item=items.findById(id).orElseThrow(()->new IllegalArgumentException("Item not found"));item.setStatus(com.college.stock.enums.ItemStatus.INACTIVE);item.setDeletedAt(java.time.LocalDateTime.now());items.save(item);}
 @GetMapping("/categories") public List<Category> categories(){return categories.findAll();}
 @PutMapping("/categories/{id}") public Category updateCategory(@PathVariable Integer id,@RequestBody Category input){Category c=categories.findById(id).orElseThrow(()->new IllegalArgumentException("Category not found"));if(input.getName()==null||input.getName().isBlank())throw new IllegalArgumentException("Category name required");c.setName(input.getName());c.setDescription(input.getDescription());return categories.save(c);}
 @DeleteMapping("/categories/{id}") public void deleteCategory(@PathVariable Integer id){if(items.findAll().stream().anyMatch(i->i.getCategory().getId().equals(id)))throw new IllegalArgumentException("Category is in use");categories.deleteById(id);}
 @PostMapping("/categories") public Category category(@RequestBody Category input){if(input.getName()==null||input.getName().isBlank())throw new IllegalArgumentException("Category name is required");if(categories.findAll().stream().anyMatch(c->c.getName().equalsIgnoreCase(input.getName())))throw new IllegalArgumentException("Category already exists");input.setId(null);return categories.save(input);}
 @GetMapping("/users") public List<User> users(){return users.findAll();}
 @PostMapping("/users") public User createUser(@RequestBody UserInput input){if(input.email()==null||input.name()==null||input.role()==null||input.password()==null||input.password().length()<8)throw new IllegalArgumentException("Name, email, role and password of at least 8 characters are required");if(users.findByEmail(input.email()).isPresent())throw new IllegalArgumentException("Email already exists");if(input.role()==com.college.stock.enums.Role.DEPARTMENT&&input.departmentId()==null)throw new IllegalArgumentException("Department is required for department users");User user=new User();user.setName(input.name());user.setEmail(input.email());user.setRole(input.role());user.setPasswordHash(passwordEncoder.encode(input.password()));user.setStatus(com.college.stock.enums.UserStatus.ACTIVE);if(input.departmentId()!=null)user.setDepartment(departments.findById(input.departmentId()).orElseThrow(()->new IllegalArgumentException("Department not found")));return users.save(user);}
 @PutMapping("/users/{id}/status") public User userStatus(@PathVariable Integer id,@RequestBody StatusInput input){User user=users.findById(id).orElseThrow(()->new IllegalArgumentException("User not found"));user.setStatus(input.status());return users.save(user);}
 public record StatusInput(com.college.stock.enums.UserStatus status){}
 public record UserInput(String name,String email,String password,com.college.stock.enums.Role role,Integer departmentId){}
 @GetMapping("/departments") public List<Department> departments(){return departments.findAll();}
 @PostMapping("/departments") public Department createDepartment(@RequestBody Department d){if(d.getName()==null||d.getCode()==null)throw new IllegalArgumentException("Department name and code required");d.setId(null);d.setCode(d.getCode().trim().toUpperCase());return departments.save(d);}
 @GetMapping("/activity-logs") public List<com.college.stock.entity.ActivityLog> activityLogs(){return activityLogs.findTop300ByOrderByCreatedAtDesc();}
 @GetMapping("/login-history") public List<com.college.stock.entity.LoginHistory> loginHistory(){return loginHistory.findTop300ByOrderByCreatedAtDesc();}
 @GetMapping("/logs") public java.util.Map<String,Object> logs(){return java.util.Map.of("activity",activityLogs(),"logins",loginHistory());}
 @GetMapping("/import-export-logs") public List<com.college.stock.entity.PdfExportLog> exportLogs(){return pdfLogs.findTop300ByOrderByCreatedAtDesc();}
 @PostMapping(value="/items/import",consumes="multipart/form-data") public java.util.Map<String,Object> importItems(@RequestParam("file") org.springframework.web.multipart.MultipartFile file){if(file.isEmpty())throw new IllegalArgumentException("Import file is empty");int imported=0,skipped=0;try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(file.getInputStream(),java.nio.charset.StandardCharsets.UTF_8))){String header=reader.readLine();if(header==null||!header.toLowerCase().contains("code")||!header.toLowerCase().contains("name"))throw new IllegalArgumentException("CSV header must include code and name");String row;while((row=reader.readLine())!=null){String[] c=row.split(",",-1);if(c.length<9||c[0].isBlank()||items.existsByItemCode(c[0].trim())){skipped++;continue;}Category category=categories.findById(Integer.valueOf(c[2].trim())).orElse(null);if(category==null){skipped++;continue;}Item item=new Item();item.setItemCode(c[0].trim());item.setItemName(c[1].trim());item.setCategory(category);item.setQuantity(new java.math.BigDecimal(c[3].trim()));item.setUnit(c[4].isBlank()?"Nos":c[4].trim());item.setUnitPrice(new java.math.BigDecimal(c[5].trim()));item.setMinimumStock(new java.math.BigDecimal(c[6].trim()));item.setStorageLocation(c[7].trim());item.setDescription(c[8].trim());item.setStatus(com.college.stock.enums.ItemStatus.ACTIVE);item.setCreatedBy(userContext.get());items.save(item);imported++;}}catch(java.io.IOException|NumberFormatException e){throw new IllegalArgumentException("Invalid CSV: "+e.getMessage());}return java.util.Map.of("imported",imported,"skipped",skipped);}
}
=======

import com.college.stock.dto.DecisionDto;
import com.college.stock.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ApprovalService approvalService;

    public AdminController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping("/requests/{id}/decision")
    public ResponseEntity<Void> decide(@PathVariable Integer id, @Valid @RequestBody DecisionDto dto) {
        approvalService.decide(id, dto);
        return ResponseEntity.ok().build();
    }
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
