package com.college.stock.util;
import org.springframework.stereotype.Component; import com.college.stock.entity.Category; import com.college.stock.repository.ItemRepository;
@Component @SuppressWarnings("null") public class ItemCodeGenerator {
 private final ItemRepository items; public ItemCodeGenerator(ItemRepository items){this.items=items;}
 public String next(Category category){String prefix=category.getName().replaceAll("[^A-Za-z]","").toUpperCase();prefix=(prefix+"CAT").substring(0,3);int max=items.findAll().stream().filter(i->i.getCategory().getId().equals(category.getId())).map(i->{try{return Integer.parseInt(i.getItemCode().substring(i.getItemCode().lastIndexOf('-')+1));}catch(Exception e){return 0;}}).max(Integer::compareTo).orElse(0);String code;int sequence=max;do{code=prefix+"-"+String.format("%03d",++sequence);}while(items.existsByItemCode(code));return code;}
}
