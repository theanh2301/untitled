package com.fruitstore;

import com.fruitstore.entity.*;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Component
@Profile("!production")
public class DataSeeder implements CommandLineRunner {
    private final EntityManager em;
    private final TransactionTemplate transactions;

    public DataSeeder(EntityManager em, TransactionTemplate transactions) {
        this.em=em;
        this.transactions=transactions;
    }

    private record Fruit(String name,String image,String origin,int price,String emoji,String category) {}
    private static final List<Fruit> FRUITS=List.of(
        new Fruit("Táo đỏ","apple","Mỹ",89000,"🍎","Trái cây nhập khẩu"),
        new Fruit("Chuối chín","banana","Đồng Nai",28000,"🍌","Trái cây trong nước"),
        new Fruit("Xoài tươi","mango","Đồng Tháp",45000,"🥭","Trái cây trong nước"),
        new Fruit("Nho tím","grapes","Ninh Thuận",98000,"🍇","Trái cây trong nước"),
        new Fruit("Dâu tây","strawberry","Đà Lạt",145000,"🍓","Trái cây theo mùa")
    );

    @Override public void run(String... args) {
        transactions.executeWithoutResult(status -> { seed(); expand(); });
    }

    private void seed() {
        Role sellerRole=role("SELLER","Người bán hàng");
        Role buyerRole=role("BUYER","Khách mua hàng");
        Role adminRole=role("ADMIN","Quản trị viên");
        // Replace only the placeholder URLs produced by the earlier sample seeder.
        var legacy=em.createQuery("select p from Product p where p.name like :name and p.imageUrl like :url",Product.class)
            .setParameter("name","Trái cây mẫu %")
            .setParameter("url","https://placehold.co/600x400?text=Fruit+%").getResultList();
        for(int i=0;i<legacy.size();i++) legacy.get(i).imageUrl=image(FRUITS.get(i%FRUITS.size()).image());
        var legacyCategories=em.createQuery("select c from Category c where c.slug like :slug and c.imageUrl is null",Category.class)
            .setParameter("slug","danh-muc-trai-cay-%").getResultList();
        for(int i=0;i<legacyCategories.size();i++) legacyCategories.get(i).imageUrl=image(FRUITS.get(i%FRUITS.size()).image());
        Map<String,Category> categories=new LinkedHashMap<>();
        for(Fruit fruit:FRUITS) categories.computeIfAbsent(fruit.category(), name -> {
            String slug=switch(name) {
                case "Trái cây trong nước" -> "local";
                case "Trái cây nhập khẩu" -> "imported";
                default -> "seasonal";
            };
            var existing=em.createQuery("select c from Category c where c.slug=:slug",Category.class)
                .setParameter("slug",slug).getResultList();
            if(!existing.isEmpty()) return existing.get(0);
            Category c=new Category();c.name=name;c.slug=slug;
            c.description="Danh mục "+name.toLowerCase(Locale.ROOT);
            c.imageUrl=image(fruit.image());em.persist(c);return c;
        });
        String[] sellerNames={"Vườn Xanh","Trái Ngọt","Freshly Market","Vườn Đà Lạt"};
        String[] buyerNames={"Minh Anh","Thu Hà","Quang Huy","Lan Anh","Hoàng Nam","Ngọc Linh",
            "Thanh Mai","Đức Minh","Bảo Trân","Hải Yến","Gia Hân","Tuấn Kiệt"};
        List<User> sellers=new ArrayList<>(),buyers=new ArrayList<>();
        for(int i=0;i<sellerNames.length;i++) sellers.add(user("freshly_seller_"+(i+1),sellerNames[i],sellerRole,i+1));
        for(int i=0;i<buyerNames.length;i++) buyers.add(user("freshly_buyer_"+(i+1),buyerNames[i],buyerRole,i+10));
        user("freshly_admin","Quản trị Freshly",adminRole,99);
        em.flush();
        List<Product> products=new ArrayList<>();
        for(Fruit fruit:FRUITS) {
            for(int pack=0;pack<3;pack++) {
                User seller=sellers.get(pack==0?FRUITS.indexOf(fruit)%sellers.size():(pack+FRUITS.indexOf(fruit))%sellers.size());
                String unit=List.of("kg","hộp 500g","giỏ 2kg").get(pack);
                String name=fruit.name()+switch(pack){case 1 -> " - hộp 500g";case 2 -> " - giỏ 2kg";default -> "";};
                var existing=em.createQuery("select p from Product p where p.name=:name and p.seller=:seller",Product.class)
                    .setParameter("name",name).setParameter("seller",seller).getResultList();
                Product product;
                if(existing.isEmpty()) {
                    product=new Product();product.name=name;product.seller=seller;product.category=categories.get(fruit.category());
                    product.price=BigDecimal.valueOf(fruit.price()).multiply(List.of(BigDecimal.ONE,new BigDecimal("0.55"),new BigDecimal("1.9")).get(pack))
                        .setScale(0,java.math.RoundingMode.HALF_UP);
                    product.unit=unit;product.stockQuantity=5+(products.size()*7)%65;product.status="AVAILABLE";
                    product.origin=fruit.origin();product.emoji=fruit.emoji();product.color="#fff0dc";
                    product.description=name+" từ "+fruit.origin()+", phù hợp dùng tươi hoặc làm món tráng miệng.";
                    product.imageUrl=image(fruit.image());em.persist(product);
                } else product=existing.get(0);
                products.add(product);
            }
        }
        em.flush();
        for(Product p:products) {
            long logs=em.createQuery("select count(l) from InventoryLog l where l.product=:p and l.note=:note",Long.class)
                .setParameter("p",p).setParameter("note","freshly-seed-v1").getSingleResult();
            if(logs==0) {
                InventoryLog l=new InventoryLog();l.product=p;l.seller=p.seller;l.changeType="IMPORT";
                l.quantityChange=p.stockQuantity;l.stockAfter=p.stockQuantity;l.note="freshly-seed-v1";em.persist(l);
            }
        }
        for(int i=0;i<24;i++) {
            String code=String.format("FRESHLY-SEED-%04d",i+1);
            if(!em.createQuery("select o from Order o where o.orderCode=:code",Order.class)
                .setParameter("code",code).getResultList().isEmpty()) continue;
            User buyer=buyers.get(i%buyers.size());
            Order o=new Order();o.orderCode=code;o.buyer=buyer;
            o.status=List.of("COMPLETED","COMPLETED","SHIPPING","CONFIRMING","CANCELLED").get(i%5);
            o.paymentMethod=i%3==0?"BANK_TRANSFER":"COD";o.paymentStatus=o.status.equals("COMPLETED")?"PAID":"UNPAID";
            o.receiverName=buyer.fullName;o.receiverEmail=buyer.email;o.receiverPhone=buyer.phone;
            o.shippingAddress=buyer.address;o.note="Đơn mẫu Freshly";o.createdAt=LocalDateTime.now().minusDays(i%12);
            o.totalAmount=BigDecimal.ZERO;em.persist(o);
            Set<Integer> used=new HashSet<>();
            for(int j=0;j<2;j++) {
                Product p=products.get((i+j*3)%products.size());
                if(!used.add(p.id)) continue;
                OrderItem item=new OrderItem();item.order=o;item.product=p;item.productName=p.name;
                item.unitPrice=p.price;item.unitSnapshot=p.unit;item.emojiSnapshot=p.emoji;
                item.quantity=1+(i+j)%3;item.subtotal=p.price.multiply(BigDecimal.valueOf(item.quantity));
                o.totalAmount=o.totalAmount.add(item.subtotal);em.persist(item);
                if(o.status.equals("COMPLETED")) {
                    ReviewEntry r=new ReviewEntry();r.orderId=o.id;r.productId=p.id;r.userName=buyer.fullName;
                    r.score=4+(i+j)%2;r.text="Trái cây tươi, đóng gói cẩn thận.";
                    r.date=o.createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant();em.persist(r);
                }
            }
        }
        for(int i=0;i<buyers.size();i++) {
            User buyer=buyers.get(i);
            if(em.find(ShoppingState.class,buyer.id)!=null) continue;
            ShoppingState state=new ShoppingState();state.userId=buyer.id;
            state.cart.put(products.get(i%products.size()).id,1+i%3);
            state.favorites.add(products.get((i+1)%products.size()).id);
            state.following.add(sellers.get(i%sellers.size()).id);
            state.promotions=i%2==0;em.persist(state);
        }
    }

    /** Extra deterministic rows for demonstrations. Existing rows are left in place. */
    private void expand() {
        // The application uses BUYER, SELLER and ADMIN. These additional labels are sample data only.
        for(int i=1;i<=47;i++) role(String.format("DEMO_ROLE_%02d",i),"Vai trò dữ liệu mẫu "+i);
        Role buyerRole=role("BUYER","Khách mua hàng");
        var buyers=new ArrayList<User>();
        for(int i=1;i<=60;i++)
            buyers.add(user(String.format("freshly_extra_buyer_%02d",i),"Khách Freshly "+i,buyerRole,100+i));
        var sellers=em.createQuery("select u from User u where u.role.name='SELLER' order by u.id",User.class).getResultList();
        String[][] varieties={
            {"Fuji","Gala","Granny Smith","Honeycrisp","Pink Lady","Golden Delicious","Red Delicious","Jonagold","Jazz","Envy"},
            {"Cavendish","Chuối sứ","Chuối cau","Chuối già","Chuối ngự","Chuối hột","Chuối tây","Chuối lùn","Lady Finger","Gros Michel"},
            {"Cát Hòa Lộc","Keo","Tượng","Cát Chu","Rất Lớn","Úc","Thái","Kent","Keitt","Ataulfo"},
            {"Nho đỏ","Nho xanh","Nho đen","Nho không hạt","Muscat","Red Globe","Kyoho","Concord","Crimson","Shine Muscat"},
            {"Đà Lạt","Nhật","Hàn Quốc","Albion","Camarosa","Festival","San Andreas","Seascape","Monterey","Sweet Charlie"}
        };
        String[] labels={"Táo","Chuối","Xoài","Nho","Dâu tây"};
        var products=new ArrayList<Product>();
        for(int f=0;f<FRUITS.size();f++) for(int v=0;v<varieties[f].length;v++) {
            Fruit fruit=FRUITS.get(f);
            String label=labels[f]+" "+varieties[f][v];
            String slug=String.format("freshly-demo-category-%d-%d",f+1,v+1);
            var cats=em.createQuery("select c from Category c where c.slug=:slug",Category.class)
                .setParameter("slug",slug).getResultList();
            Category category;
            if(cats.isEmpty()) {
                category=new Category();category.name=label;category.slug=slug;
                category.description="Danh mục mẫu "+label;category.imageUrl=image(fruit.image());em.persist(category);
            } else category=cats.get(0);
            String name=label+" - gói mẫu";
            var rows=em.createQuery("select p from Product p where p.name=:name and p.seller=:seller",Product.class)
                .setParameter("name",name).setParameter("seller",sellers.get((f+v)%sellers.size())).getResultList();
            Product p;
            if(rows.isEmpty()) {
                p=new Product();p.name=name;p.category=category;p.seller=sellers.get((f+v)%sellers.size());
                p.price=BigDecimal.valueOf(fruit.price()+v*1500L);p.unit="kg";p.stockQuantity=20+(f*10+v)%60;
                p.origin=fruit.origin();p.emoji=fruit.emoji();p.color="#fff0dc";
                p.description="Sản phẩm mẫu "+label+". Ảnh minh họa loại trái cây.";
                p.imageUrl=image(fruit.image());p.status="AVAILABLE";em.persist(p);
            } else p=rows.get(0);
            products.add(p);
            long logs=em.createQuery("select count(l) from InventoryLog l where l.product=:p and l.note=:note",Long.class)
                .setParameter("p",p).setParameter("note","freshly-seed-v2").getSingleResult();
            if(logs==0) {
                InventoryLog l=new InventoryLog();l.product=p;l.seller=p.seller;l.changeType="IMPORT";
                l.quantityChange=p.stockQuantity;l.stockAfter=p.stockQuantity;l.note="freshly-seed-v2";em.persist(l);
            }
        }
        em.flush();
        for(int i=0;i<100;i++) {
            String code=String.format("FRESHLY-EXTRA-%04d",i+1);
            if(!em.createQuery("select o from Order o where o.orderCode=:code",Order.class)
                .setParameter("code",code).getResultList().isEmpty()) continue;
            User buyer=buyers.get(i%buyers.size());
            Order o=new Order();o.orderCode=code;o.buyer=buyer;o.status=i%5==4?"CANCELLED":i%5==3?"SHIPPING":i%5==2?"CONFIRMING":"COMPLETED";
            o.paymentMethod=i%2==0?"COD":"BANK_TRANSFER";o.paymentStatus=o.status.equals("COMPLETED")?"PAID":"UNPAID";
            o.receiverName=buyer.fullName;o.receiverEmail=buyer.email;o.receiverPhone=buyer.phone;o.shippingAddress=buyer.address;
            o.note="Đơn mẫu mở rộng";o.createdAt=LocalDateTime.now().minusDays(i%30);o.totalAmount=BigDecimal.ZERO;em.persist(o);
            for(int j=0;j<2;j++) {
                Product p=products.get((i+j*17)%products.size());
                OrderItem item=new OrderItem();item.order=o;item.product=p;item.productName=p.name;item.unitPrice=p.price;
                item.unitSnapshot=p.unit;item.emojiSnapshot=p.emoji;item.quantity=1+(i+j)%3;
                item.subtotal=p.price.multiply(BigDecimal.valueOf(item.quantity));o.totalAmount=o.totalAmount.add(item.subtotal);em.persist(item);
                if(o.status.equals("COMPLETED")) {
                    ReviewEntry r=new ReviewEntry();r.orderId=o.id;r.productId=p.id;r.userName=buyer.fullName;
                    r.score=4+(i+j)%2;r.text="Trái cây tươi, giao hàng đúng hẹn.";
                    r.date=o.createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant();em.persist(r);
                }
            }
        }
        for(int i=0;i<buyers.size();i++) {
            User buyer=buyers.get(i);
            if(em.find(ShoppingState.class,buyer.id)!=null) continue;
            ShoppingState state=new ShoppingState();state.userId=buyer.id;
            state.cart.put(products.get(i%products.size()).id,1);
            state.cart.put(products.get((i+1)%products.size()).id,2);
            state.unselected.add(products.get((i+1)%products.size()).id);
            state.favorites.add(products.get((i+2)%products.size()).id);
            state.following.add(sellers.get(i%sellers.size()).id);em.persist(state);
        }
    }

    private String image(String name) { return "/images/fruits/"+name+".jpg"; }

    private Role role(String name,String description) {
        var rows=em.createQuery("select r from Role r where r.name=:name",Role.class)
            .setParameter("name",name).getResultList();
        if(!rows.isEmpty()) return rows.get(0);
        Role r=new Role();r.name=name;r.description=description;em.persist(r);return r;
    }

    private User user(String username,String name,Role role,int number) {
        var rows=em.createQuery("select u from User u where u.username=:name",User.class)
            .setParameter("name",username).getResultList();
        if(!rows.isEmpty()) return rows.get(0);
        User u=new User();u.username=username;u.email=username+"@freshly.test";u.role=role;
        u.passwordHash="{noop}DemoPassword123!";
        u.fullName=name;u.phone=String.format("090%07d",number);
        u.address="Địa chỉ mẫu "+number+", Việt Nam";u.active=true;em.persist(u);return u;
    }
}
