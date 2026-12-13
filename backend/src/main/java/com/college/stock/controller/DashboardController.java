package com.college.stock.controller;
import com.college.stock.repository.*; import com.college.stock.security.CurrentUser; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/dashboard") public class DashboardController {
 private final ItemRepository items; private final RequestRepository requests; private final CurrentUser current;
 public DashboardController(ItemRepository items,RequestRepository requests,CurrentUser current){this.items=items;this.requests=requests;this.current=current;}
 @GetMapping public Map<String,Object> summary(){var u=current.get();var result=new java.util.LinkedHashMap<String,Object>();result.put("activeItems",items.findByStatus(com.college.stock.enums.ItemStatus.ACTIVE).size());result.put("lowStockItems",items.findByStatus(com.college.stock.enums.ItemStatus.ACTIVE).stream().filter(i->i.getQuantity().compareTo(i.getMinimumStock())<=0).count());result.put("myRequests",u.getDepartment()==null?0:requests.findByDepartment(u.getDepartment().getId()).size());result.put("pendingRequests",requests.findPendingDepartmentRequests().size());return result;}
}
