package com.fruitstore.service;
import com.fruitstore.entity.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service @Transactional(readOnly=true)
public class CatalogService {
 private final EntityManager em;
 private final org.springframework.core.env.Environment environment;
 public CatalogService(EntityManager em,org.springframework.core.env.Environment environment){this.em=em;this.environment=environment;}
 private ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy dữ liệu");}
 private Map<String,Object> product(Product p,boolean detail){
  Map<String,Object> m=new LinkedHashMap<>();m.put("id",p.id);m.put("name",p.name);m.put("category",p.category.name);
  m.put("price",p.price);m.put("stock",p.stockQuantity);m.put("unit",p.unit);m.put("imageUrl",p.imageUrl);
  m.put("shopId",p.seller.id);m.put("origin",p.origin==null?"":p.origin);m.put("emoji",p.emoji==null?"🍎":p.emoji);
  m.put("color",p.color==null?"#fff0dc":p.color);if(detail)m.put("description",p.description);return m;
 }
 private Product find(int id){Product p=em.find(Product.class,id);if(p==null||!"AVAILABLE".equals(p.status))throw missing();return p;}
 private List<Map<String,Object>> views(List<Product> products,boolean detail){
  if(products.isEmpty())return List.of();
  var ids=products.stream().map(p->p.id).toList();
  Map<Integer,Number> ratings=new HashMap<>(),sold=new HashMap<>();
  for(Object[] row:em.createQuery("select r.productId,avg(r.score) from ReviewEntry r where r.productId in :ids group by r.productId",Object[].class)
   .setParameter("ids",ids).getResultList())ratings.put((Integer)row[0],(Number)row[1]);
  for(Object[] row:em.createQuery("select i.product.id,sum(i.quantity) from OrderItem i where i.product.id in :ids and i.order.status=:status group by i.product.id",Object[].class)
   .setParameter("ids",ids).setParameter("status","COMPLETED").getResultList())sold.put((Integer)row[0],(Number)row[1]);
  return products.stream().map(p->{var m=product(p,detail);m.put("rating",ratings.getOrDefault(p.id,0));m.put("sold",sold.getOrDefault(p.id,0));return m;}).toList();
 }
 public Map<String,Object> detail(int id){return views(List.of(find(id)),true).get(0);}
 public List<Map<String,Object>> categories(){return em.createQuery("select c from Category c order by c.id",Category.class)
  .getResultList().stream().map(c->{
   Map<String,Object> m=new LinkedHashMap<>();m.put("id",c.id);m.put("name",c.name);
   m.put("slug",c.slug);m.put("imageUrl",c.imageUrl);return m;
  }).toList();}
 public Map<String,Object> products(String search,String category,int page,int limit,Integer shop,String sort){
  if(page<1||limit<1||limit>100||(long)(page-1)*limit>Integer.MAX_VALUE)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  String where=" from Product p where p.status=:status";
  if(search!=null&&!search.isBlank())where+=" and lower(p.name) like :search";
  if(category!=null&&!category.isBlank())where+=" and (p.category.slug=:category or p.category.name=:category)";
  if(shop!=null)where+=" and p.seller.id=:shop";
  String order=switch(sort==null?"":sort){case "" -> " order by p.id";
   case "best_selling" -> " order by (select sum(i.quantity) from OrderItem i where i.product=p and i.order.status='COMPLETED') desc nulls last,p.id";
   case "price_asc" -> " order by p.price asc,p.id";case "price_desc" -> " order by p.price desc,p.id";
   default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);};
  var list=em.createQuery("select p"+where+order,Product.class);var count=em.createQuery("select count(p)"+where,Long.class);
  list.setParameter("status","AVAILABLE");count.setParameter("status","AVAILABLE");
  if(search!=null&&!search.isBlank()){String v="%"+search.trim().toLowerCase(Locale.ROOT)+"%";list.setParameter("search",v);count.setParameter("search",v);}
  if(category!=null&&!category.isBlank()){list.setParameter("category",category);count.setParameter("category",category);}
  if(shop!=null){list.setParameter("shop",shop);count.setParameter("shop",shop);}
  return Map.of("items",views(list.setFirstResult((page-1)*limit).setMaxResults(limit).getResultList(),false),"total",count.getSingleResult());
 }
 public Map<String,Object> shop(int id){User u=em.find(User.class,id);if(u==null||!"SELLER".equals(u.role.name))throw missing();
  long count=em.createQuery("select count(p) from Product p where p.seller.id=:id and p.status=:status",Long.class)
   .setParameter("id",id).setParameter("status","AVAILABLE").getSingleResult();
  Map<String,Object> m=new LinkedHashMap<>();
  m.put("id",u.id);m.put("name",u.fullName);m.put("productCount",count);m.put("logo","🍎");m.put("tone","#fff0dc");
  m.put("tagline","");m.put("deliveryEstimate","");
  var ratings=em.createQuery("select avg(r.score) from ReviewEntry r where r.productId in (select p.id from Product p where p.seller.id=:id)",Double.class)
   .setParameter("id",id).getSingleResult();
  long all=em.createQuery("select count(r) from ReviewEntry r where r.productId in (select p.id from Product p where p.seller.id=:id)",Long.class)
   .setParameter("id",id).getSingleResult();
  long positive=em.createQuery("select count(r) from ReviewEntry r where r.score>=4 and r.productId in (select p.id from Product p where p.seller.id=:id)",Long.class)
   .setParameter("id",id).getSingleResult();
  m.put("rating",ratings==null?0:ratings);m.put("positiveRate",all==0?0:100.0*positive/all);
  boolean following=false;
  if(environment.acceptsProfiles(org.springframework.core.env.Profiles.of("demo"))){
   var buyers=em.createQuery("select u.id from User u where u.role.name='BUYER' order by u.id",Integer.class).setMaxResults(1).getResultList();
   if(!buyers.isEmpty()){var state=em.find(com.fruitstore.entity.ShoppingState.class,buyers.get(0));following=state!=null&&state.following.contains(id);}
  }
  m.put("following",following);return m;
 }
 public Map<String,Object> related(int id){Product p=find(id);
  var same=em.createQuery("select p from Product p where p.id<>:id and p.status=:status and p.seller.id=:shop order by p.id",Product.class)
   .setParameter("id",id).setParameter("status","AVAILABLE").setParameter("shop",p.seller.id).setMaxResults(8).getResultList();
  var other=em.createQuery("select p from Product p where p.status=:status and p.seller.id<>:shop order by p.id",Product.class)
   .setParameter("status","AVAILABLE").setParameter("shop",p.seller.id).setMaxResults(8).getResultList();
  return Map.of("sameShop",views(same,false),"otherShops",views(other,false));
 }
}
