package com.fruitstore.service;
import com.fruitstore.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Service @Transactional
public class OrderService {
 private final DemoData d;
 public OrderService(DemoData d){this.d=d;}
 private Order find(String code,boolean lock){
  var q=d.em.createQuery("select o from Order o where o.orderCode=:code",Order.class).setParameter("code",code);
  if(lock)q.setLockMode(LockModeType.PESSIMISTIC_WRITE);
  return q.getResultStream().findFirst().orElseThrow(d::missing);
 }
 private List<OrderItem> lines(Order o){return d.em.createQuery("select i from OrderItem i where i.order=:o",OrderItem.class).setParameter("o",o).getResultList();}
 private Map<String,Object> view(Order o){
  Map<String,Object> m=new LinkedHashMap<>();m.put("id",o.orderCode);m.put("date",o.createdAt);
  m.put("status",o.status);m.put("paymentMethod",o.paymentMethod);m.put("note",o.note);
  Map<String,Object> c=new LinkedHashMap<>();c.put("name",o.receiverName);c.put("phone",o.receiverPhone);
  c.put("address",o.shippingAddress);c.put("email",o.receiverEmail==null?(o.buyer==null?"":o.buyer.email):o.receiverEmail);m.put("customer",c);
  m.put("items",lines(o).stream().map(i -> Map.of("productId",i.product.id,"name",i.productName,
   "price",i.unitPrice,"quantity",i.quantity,"unit",i.unitSnapshot==null?i.product.unit:i.unitSnapshot,"emoji",i.emojiSnapshot==null?"🍎":i.emojiSnapshot)).toList());
  m.put("subtotal",o.totalAmount);m.put("shippingFee",0);m.put("total",o.totalAmount);
  m.put("reviewed",d.em.createQuery("select count(r) from ReviewEntry r where r.orderId=:id",Long.class)
   .setParameter("id",o.id).getSingleResult()>0);return m;
 }
 public Object create(Map<String,Object>b){
  if(!(b.get("items") instanceof List<?> raw) || raw.isEmpty() || !(b.get("customer") instanceof Map<?,?> c))throw d.bad();
  for(String k:List.of("name","email","phone","address"))if(c.get(k)==null || c.get(k).toString().isBlank())throw d.bad();
  String method=String.valueOf(b.get("paymentMethod"));if(!Set.of("COD","BANK_TRANSFER").contains(method))throw d.bad();
  TreeMap<Integer,Integer> quantities=new TreeMap<>();
  for(Object x:raw){if(!(x instanceof Map<?,?> line) || !(line.get("productId") instanceof Number id) ||
   !(line.get("quantity") instanceof Number qty) || qty.intValue()<1 || qty.intValue()>10000)throw d.bad();
   quantities.merge(id.intValue(),qty.intValue(),Integer::sum);}
  Order o=new Order();o.orderCode="FR"+UUID.randomUUID().toString().replace("-","").substring(0,20);
  o.buyer=d.user("BUYER");o.status="CONFIRMING";o.paymentMethod=method;o.receiverName=c.get("name").toString();
  o.receiverEmail=c.get("email").toString();o.receiverPhone=c.get("phone").toString();o.shippingAddress=c.get("address").toString();
  o.note=Objects.toString(b.get("note"),"");o.totalAmount=BigDecimal.ZERO;
  List<Product> products=new ArrayList<>();
  for(var e:quantities.entrySet()){Product p=d.em.find(Product.class,e.getKey(),LockModeType.PESSIMISTIC_WRITE);
   if(p==null)throw d.missing();if(!"AVAILABLE".equals(p.status)||p.stockQuantity<e.getValue())throw d.conflict();
   products.add(p);o.totalAmount=o.totalAmount.add(p.price.multiply(BigDecimal.valueOf(e.getValue())));}
  d.em.persist(o);d.em.flush();
  for(Product p:products){int n=quantities.get(p.id);p.stockQuantity-=n;OrderItem i=new OrderItem();i.order=o;i.product=p;
   i.productName=p.name;i.unitSnapshot=p.unit;i.emojiSnapshot=p.emoji;i.unitPrice=p.price;i.quantity=n;i.subtotal=p.price.multiply(BigDecimal.valueOf(n));d.em.persist(i);}
  return view(o);
 }
 public Object detail(String code){Order o=find(code,false);if(o.buyer==null || !o.buyer.id.equals(d.user("BUYER").id))throw d.missing();return view(o);}
 public Object list(String status,boolean seller){
  var orders=d.em.createQuery("select o from Order o order by o.id desc",Order.class).getResultList();
  Integer id=d.user(seller?"SELLER":"BUYER").id;
  orders=orders.stream().filter(o -> seller?lines(o).stream().anyMatch(i->i.product.seller.id.equals(id)):o.buyer!=null&&o.buyer.id.equals(id)).toList();
  long processing=orders.stream().filter(o->Set.of("CONFIRMING","SHIPPING","PENDING").contains(o.status)).count();
  long completed=orders.stream().filter(o->"COMPLETED".equals(o.status)).count();
  long cancelled=orders.stream().filter(o->"CANCELLED".equals(o.status)).count();
  var filtered=orders.stream().filter(o -> status.equalsIgnoreCase("all") ||
   (status.equalsIgnoreCase("processing")?Set.of("CONFIRMING","SHIPPING","PENDING").contains(o.status):o.status.equalsIgnoreCase(status))).map(this::view).toList();
  return Map.of("items",filtered,"total",filtered.size(),"counts",Map.of("all",orders.size(),"processing",processing,"completed",completed,"cancelled",cancelled));
 }
 public Object cancel(String code){Order o=find(code,true);if(o.buyer==null || !o.buyer.id.equals(d.user("BUYER").id))throw d.missing();
  if(!Set.of("CONFIRMING","SHIPPING").contains(o.status))throw d.conflict();
  for(OrderItem i:lines(o)){Product p=d.em.find(Product.class,i.product.id,LockModeType.PESSIMISTIC_WRITE);p.stockQuantity+=i.quantity;}
  o.status="CANCELLED";return view(o);
 }
 public Object status(String code,String status){Order o=find(code,true);Integer seller=d.user("SELLER").id;
  if(lines(o).stream().anyMatch(i->!i.product.seller.id.equals(seller)))throw d.missing();
  if(!("CONFIRMING".equals(o.status)&&"SHIPPING".equals(status) || "SHIPPING".equals(o.status)&&"COMPLETED".equals(status)))throw d.conflict();
  o.status=status;return view(o);
 }
 public Object review(String code,int score,String text){
  Order o=find(code,true);if(o.buyer==null || !o.buyer.id.equals(d.user("BUYER").id))throw d.missing();
  if(score<1||score>5||text==null||text.length()>2000)throw d.bad();
  if(!"COMPLETED".equals(o.status))throw d.conflict();
  if(d.em.createQuery("select count(r) from ReviewEntry r where r.orderId=:id",Long.class).setParameter("id",o.id).getSingleResult()>0)throw d.conflict();
  var result=new ArrayList<ReviewEntry>();Set<Integer> seen=new HashSet<>();
  for(OrderItem i:lines(o)){if(!seen.add(i.product.id))continue;ReviewEntry r=new ReviewEntry();r.orderId=o.id;r.productId=i.product.id;
   r.userName=o.buyer.fullName;r.score=score;r.text=text;r.date=Instant.now();d.em.persist(r);result.add(r);}
  return Map.of("items",result);
 }
 public Object reviews(int id){d.product(id);var rows=d.em.createQuery("select r from ReviewEntry r where r.productId=:id order by r.id desc",ReviewEntry.class)
  .setParameter("id",id).getResultList();return Map.of("items",rows,"total",rows.size());}
}
