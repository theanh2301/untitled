package com.fruitstore.service;
import com.fruitstore.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
@Service @Transactional
public class SellerService {
 private final DemoData d;
 public SellerService(DemoData d){this.d=d;}
 private Product own(int id){Product p=d.product(id);if(!p.seller.id.equals(d.user("SELLER").id))throw d.missing();return p;}
 public Object list(String search,String stock){
  var rows=d.em.createQuery("select p from Product p where p.seller.id=:id and p.status=:status order by p.id",Product.class)
   .setParameter("id",d.user("SELLER").id).setParameter("status","AVAILABLE").getResultList().stream()
   .filter(p->search==null||p.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
   .filter(p->stock==null||stock.equals("all")||stock.equals("low")&&p.stockQuantity>0&&p.stockQuantity<10||stock.equals("out")&&p.stockQuantity==0)
   .map(d::productView).toList();return Map.of("items",rows,"total",rows.size());
 }
 public Object save(Integer id,Map<String,Object>b){
  Product p=id==null?new Product():own(id);
  if(id==null){p.seller=d.user("SELLER");p.status="AVAILABLE";p.unit="kg";p.price=BigDecimal.ZERO;p.stockQuantity=0;}
  if(b.containsKey("name"))p.name=Objects.toString(b.get("name"),"").trim();
  if(b.containsKey("unit"))p.unit=Objects.toString(b.get("unit"),"").trim();
  if(b.containsKey("origin"))p.origin=Objects.toString(b.get("origin"),"");
  if(b.containsKey("emoji"))p.emoji=Objects.toString(b.get("emoji"),"");
  if(b.containsKey("color"))p.color=Objects.toString(b.get("color"),"");
  if(b.containsKey("description"))p.description=Objects.toString(b.get("description"),"");
  if(b.containsKey("price"))try{p.price=new BigDecimal(b.get("price").toString());}catch(Exception e){throw d.bad();}
  if(b.containsKey("stock"))try{p.stockQuantity=Integer.valueOf(b.get("stock").toString());}catch(Exception e){throw d.bad();}
  if(b.containsKey("category")){
   String name=b.get("category").toString();
   p.category=d.em.createQuery("select c from Category c where c.name=:name or c.slug=:name",Category.class)
    .setParameter("name",name).setMaxResults(1).getResultStream().findFirst().orElseThrow(d::bad);
  }
  if(p.name==null||p.name.isBlank()||p.unit.isBlank()||p.category==null||p.price.signum()<0||p.stockQuantity<0)throw d.bad();
  if(id==null)d.em.persist(p);return d.productView(p);
 }
 public void delete(int id){own(id).status="INACTIVE";}
 public Object analytics(LocalDate from,LocalDate to,boolean dashboard){
  if(from==null||to==null||to.isBefore(from)||from.plusDays(366).isBefore(to))throw d.bad();
  Integer seller=d.user("SELLER").id;
  var products=d.em.createQuery("select p from Product p where p.seller.id=:id and p.status=:status",Product.class)
   .setParameter("id",seller).setParameter("status","AVAILABLE").getResultList();
  var lines=d.em.createQuery("select i from OrderItem i where i.product.seller.id=:id and i.order.status=:status",OrderItem.class)
   .setParameter("id",seller).setParameter("status","COMPLETED").getResultList();
  BigDecimal revenue=BigDecimal.ZERO;long units=0;Set<Integer> orders=new HashSet<>(),customers=new HashSet<>();
  Map<LocalDate,BigDecimal> series=new LinkedHashMap<>();for(LocalDate day=from;!day.isAfter(to);day=day.plusDays(1))series.put(day,BigDecimal.ZERO);
  Map<Integer,Long> sold=new HashMap<>();
  for(OrderItem i:lines){if(i.order.createdAt==null)continue;LocalDate date=i.order.createdAt.toLocalDate();
   if(!series.containsKey(date))continue;revenue=revenue.add(i.subtotal);units+=i.quantity;orders.add(i.order.id);if(i.order.buyer!=null)customers.add(i.order.buyer.id);
   series.put(date,series.get(date).add(i.subtotal));sold.merge(i.product.id,(long)i.quantity,Long::sum);}
  var top=products.stream().sorted(Comparator.<Product>comparingLong(p->sold.getOrDefault(p.id,0L)).reversed()).limit(5).map(d::productView).toList();
  var points=series.entrySet().stream().map(e->Map.of("date",e.getKey().toString(),"revenue",e.getValue())).toList();
  Map<String,Object> result=new LinkedHashMap<>();result.put("revenue",revenue);result.put("series",points);result.put("topProducts",top);
  if(dashboard){result.put("orderCount",orders.size());result.put("newCustomerCount",customers.size());
   result.put("lowStockCount",products.stream().filter(p->p.stockQuantity<10).count());result.put("inventory",products.stream().map(d::productView).toList());}
  else{result.put("unitsSold",units);result.put("productCount",products.size());Double rating=d.em.createQuery("select avg(r.score) from ReviewEntry r where r.productId in :ids",Double.class)
    .setParameter("ids",products.isEmpty()?List.of(-1):products.stream().map(p->p.id).toList()).getSingleResult();
   result.put("averageRating",rating==null?0:rating);}
  return result;
 }
}
