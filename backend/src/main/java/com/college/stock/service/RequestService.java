package com.college.stock.service;

<<<<<<< HEAD
import com.college.stock.dto.*; import com.college.stock.entity.*; import com.college.stock.enums.*;
import com.college.stock.repository.*; import com.college.stock.security.CurrentUser; import com.college.stock.util.RequestNoGenerator;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.*; import java.time.LocalDateTime;

@Service public class RequestService {
 private final RequestRepository requests; private final ItemRepository items; private final CurrentUser current; private final RequestNoGenerator numbers; private final AuditService audit;
 public RequestService(RequestRepository requests, ItemRepository items, CurrentUser current, RequestNoGenerator numbers, AuditService audit){this.requests=requests;this.items=items;this.current=current;this.numbers=numbers;this.audit=audit;}
 @Transactional public Request create(NewRequestDto dto){
  User user=current.get(); if(user.getDepartment()==null) throw new IllegalArgumentException("Your account is not linked to a department");
  if(dto==null||dto.purpose()==null||dto.purpose().isBlank()||dto.items()==null||dto.items().isEmpty()) throw new IllegalArgumentException("Purpose and at least one item are required");
  Request r=new Request(); r.setRequestNo(numbers.next());r.setRequestedBy(user);r.setDepartment(user.getDepartment());r.setPurpose(dto.purpose().trim());r.setStatus(RequestStatus.PENDING_IETW);
  java.util.Set<Integer> uniqueItems=new java.util.HashSet<>();
  for(LineDto line:dto.items()){if(line==null||line.itemId()==null||line.quantity()==null||line.quantity().signum()<=0||line.quantity().stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Each item needs a positive whole-number quantity");if(!uniqueItems.add(line.itemId()))throw new IllegalArgumentException("Add each item once per request");Item item=items.findById(line.itemId()).orElseThrow(()->new IllegalArgumentException("Unknown item")); if(item.getStatus()!=ItemStatus.ACTIVE)throw new IllegalArgumentException("Item is inactive"); RequestItem ri=new RequestItem();ri.setRequest(r);ri.setItem(item);ri.setRequestedQuantity(line.quantity());ri.setIetwRecommendedQty(line.quantity());ri.setJustification(line.justification());r.getItems().add(ri);}
  Request saved=requests.save(r);audit.log("Created request "+saved.getRequestNo());return saved;
 }
 public List<Request> forDepartment(Integer departmentId){return requests.findDetailedByDepartment(departmentId);}
 @Transactional(readOnly=true) public Request findForDepartment(Integer id,Integer departmentId){Request r=requests.findById(id).orElseThrow(()->new com.college.stock.exception.NotFoundException("Request not found"));if(!r.getDepartment().getId().equals(departmentId))throw new org.springframework.security.access.AccessDeniedException("Request belongs to another department");return r;}
}
=======
import com.college.stock.dto.*;
import com.college.stock.entity.*;
import com.college.stock.enums.*;
import com.college.stock.exception.NotFoundException;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.RequestNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {

    private final RequestRepository requestRepo;
    private final ItemRepository itemRepo;
    private final RequestNoGenerator noGen;
    private final CurrentUser currentUser;
    private final AuditService audit;

    public RequestService(RequestRepository requestRepo, ItemRepository itemRepo, RequestNoGenerator noGen,
            CurrentUser currentUser, AuditService audit) {
        this.requestRepo = requestRepo;
        this.itemRepo = itemRepo;
        this.noGen = noGen;
        this.currentUser = currentUser;
        this.audit = audit;
    }

    @Transactional
    public Request create(NewRequestDto dto) {
        User user = currentUser.get();
        Request request = new Request();
        request.setRequestNo(noGen.next());
        request.setDepartment(user.getDepartment());
        request.setRequestedBy(user);
        request.setPurpose(dto.purpose());
        request.setStatus(RequestStatus.PENDING_IETW);

        for (LineDto line : dto.lines()) {
            Item item = itemRepo.findById(line.itemId()).orElseThrow(() -> new NotFoundException("Item not found"));
            RequestItem ri = new RequestItem();
            ri.setRequest(request);
            ri.setItem(item);
            ri.setRequestedQuantity(line.quantity());
            ri.setJustification(line.justification());
            request.getItems().add(ri);
        }

        Request saved = requestRepo.save(request);
        audit.log("Created request " + saved.getRequestNo());
        return saved;
    }

    public List<Request> listForDepartment() {
        return requestRepo.findByDepartment(currentUser.get().getDepartment().getId());
    }
}
>>>>>>> f1c5d877e936e3a279a1892a8838a3b48d47040c
