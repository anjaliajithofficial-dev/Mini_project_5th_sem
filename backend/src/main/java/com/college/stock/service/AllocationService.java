package com.college.stock.service;

import com.college.stock.dto.AllocationDto; import com.college.stock.entity.*; import com.college.stock.enums.*;
import com.college.stock.exception.*; import com.college.stock.repository.*; import com.college.stock.security.CurrentUser;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.math.BigDecimal; import java.time.LocalDateTime;

@Service public class AllocationService {
 private final RequestRepository requests; private final DepartmentRepository departments; private final DepartmentInventoryRepository inventory; private final StockService stock; private final CurrentUser current;
 public AllocationService(RequestRepository requests,DepartmentRepository departments,DepartmentInventoryRepository inventory,StockService stock,CurrentUser current){this.requests=requests;this.departments=departments;this.inventory=inventory;this.stock=stock;this.current=current;}
 @Transactional public void issue(Integer requestId, AllocationDto dto){
  requests.findByIdForUpdate(requestId).orElseThrow(()->new NotFoundException("Request not found"));
  Request r=requests.findDetailedById(requestId).orElseThrow(()->new NotFoundException("Request not found"));
  if(r.getStatus()!=RequestStatus.APPROVED_BY_GSSSR&&r.getStatus()!=RequestStatus.PARTIALLY_APPROVED_BY_GSSSR&&r.getStatus()!=RequestStatus.PARTIALLY_ISSUED)throw new InvalidRequestStateException("Request is not approved for distribution");
  if(dto==null||dto.allocations()==null)throw new IllegalArgumentException("Allocation lines are required");
  if(r.getSourceRequestIds()==null||r.getSourceRequestIds().isBlank())throw new InvalidRequestStateException("Consolidated request has no source department requests");
  java.util.Map<Integer,Integer> allocatedByItem=new java.util.HashMap<>();
  java.util.Map<String,Integer> originalDemand=new java.util.HashMap<>();
  if(r.getSourceRequestIds()!=null)for(String value:r.getSourceRequestIds().split(",")){Request source=requests.findById(Integer.valueOf(value)).orElse(null);if(source!=null)for(RequestItem sourceItem:source.getItems()){String key=source.getDepartment().getId()+":"+sourceItem.getItem().getId();originalDemand.merge(key,sourceItem.getRequestedQuantity().intValue(),Integer::sum);}}
  for(var a:dto.allocations()){
   RequestItem ri=r.getItems().stream().filter(x->x.getId().equals(a.requestItemId())).findFirst().orElseThrow(()->new IllegalArgumentException("Invalid request item"));
   if(a.quantity()==null||a.quantity()<0)throw new IllegalArgumentException("Allocation cannot be negative");
   BigDecimal qty=BigDecimal.valueOf(a.quantity());
   if(qty.add(ri.getIssuedQuantity()).compareTo(ri.getGsssrApprovedQty())>0)throw new IllegalArgumentException("Allocation exceeds approved quantity");
   if(qty.signum()==0)continue;
   int totalForItem=allocatedByItem.merge(ri.getId(),a.quantity(),Integer::sum)+ri.getIssuedQuantity().intValue();
   if(totalForItem>ri.getGsssrApprovedQty().intValue())throw new IllegalArgumentException("Department allocations exceed approved quantity");
   Department dept=departments.findById(a.departmentId()).orElseThrow(()->new NotFoundException("Department not found"));
   int demand=originalDemand.getOrDefault(dept.getId()+":"+ri.getItem().getId(),0);
   int departmentAlreadyAllocated=dto.allocations().stream().filter(x->x.requestItemId().equals(ri.getId())&&x.departmentId().equals(dept.getId())&&x.quantity()!=null).mapToInt(AllocationDto.AllocationLine::quantity).sum()-a.quantity();
   if(departmentAlreadyAllocated+a.quantity()>demand)throw new IllegalArgumentException("Department allocation exceeds its requested quantity");
   stock.record(ri.getItem().getId(),TxnType.OUTWARD,qty,"Issued to "+dept.getName()+": "+dto.remarks(),ri.getId());
   DepartmentItemId key=new DepartmentItemId(dept.getId(),ri.getItem().getId());
   DepartmentInventory di=inventory.findById(key).orElseGet(()->{DepartmentInventory x=new DepartmentInventory();x.setId(key);x.setDepartment(dept);x.setItem(ri.getItem());x.setQuantity(BigDecimal.ZERO);return x;});
   di.setQuantity(di.getQuantity().add(qty));di.setUpdatedAt(LocalDateTime.now());inventory.save(di);
   ri.setIssuedQuantity(ri.getIssuedQuantity().add(qty));
  }
  boolean complete=r.getItems().stream().allMatch(i->i.getIssuedQuantity().compareTo(i.getGsssrApprovedQty())>=0);
  r.setAdminIssuedBy(current.get());r.setAdminIssuedAt(LocalDateTime.now());r.setStatus(complete?RequestStatus.ISSUED:RequestStatus.PARTIALLY_ISSUED);requests.save(r);
 }
}
