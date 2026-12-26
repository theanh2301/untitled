package com.fruitstore;

import com.fruitstore.entity.*;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;

/** Inserts a small, repeatable development dataset without duplicating rows on restart. */
@Component
@Profile("!production")
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final int MIN_ROWS = 100;

    private final EntityManager entityManager;
    private final TransactionTemplate transactions;

    public DataSeeder(EntityManager entityManager, TransactionTemplate transactions) {
        this.entityManager = entityManager;
        this.transactions = transactions;
    }

    @Override
    public void run(String... args) {
        transactions.executeWithoutResult(status -> seed());
    }

    private void seed() {
        Role sellerRole = role("SELLER", "Người bán hàng");
        Role buyerRole = role("BUYER", "Khách mua hàng");
        role("ADMIN", "Quản trị viên");

        ensureCategories();
        ensureUsers(sellerRole, buyerRole);
        entityManager.flush();

        List<Category> categories = entityManager.createQuery("select c from Category c order by c.id", Category.class).getResultList();
        List<User> sellers = entityManager.createQuery("select u from User u where u.role.name = 'SELLER' order by u.id", User.class).getResultList();
        List<User> buyers = entityManager.createQuery("select u from User u where u.role.name = 'BUYER' order by u.id", User.class).getResultList();
        if (categories.isEmpty() || sellers.isEmpty() || buyers.isEmpty()) {
            throw new IllegalStateException("Không đủ category, seller hoặc buyer để tạo dữ liệu mẫu.");
        }

        ensureProducts(categories, sellers);
        entityManager.flush();
        List<Product> products = entityManager.createQuery("select p from Product p order by p.id", Product.class).getResultList();
        ensureOrders(buyers);
        entityManager.flush();
        List<Order> orders = entityManager.createQuery("select o from Order o order by o.id", Order.class).getResultList();
        ensureOrderItems(orders, products);
        ensureInventoryLogs(products, sellers);
        entityManager.flush();
        log.info("Seed counts: categories={}, users={}, products={}, orders={}, order_items={}, inventory_logs={}",
                count(Category.class), count(User.class), count(Product.class), count(Order.class),
                count(OrderItem.class), count(InventoryLog.class));
    }

    private Role role(String name, String description) {
        List<Role> rows = entityManager.createQuery("select r from Role r where r.name = :name", Role.class)
                .setParameter("name", name).setMaxResults(1).getResultList();
        if (!rows.isEmpty()) return rows.get(0);
        Role role = new Role();
        role.name = name;
        role.description = description;
        entityManager.persist(role);
        return role;
    }

    private void ensureCategories() {
        long count = count(Category.class);
        for (long i = count + 1; i <= MIN_ROWS; i++) {
            Category c = new Category();
            c.name = "Danh mục trái cây " + i;
            c.slug = "danh-muc-trai-cay-" + i;
            c.description = "Danh mục dữ liệu mẫu số " + i;
            entityManager.persist(c);
        }
    }

    private void ensureUsers(Role sellerRole, Role buyerRole) {
        long sellers = entityManager.createQuery("select count(u) from User u where u.role.name = 'SELLER'", Long.class).getSingleResult();
        long buyers = entityManager.createQuery("select count(u) from User u where u.role.name = 'BUYER'", Long.class).getSingleResult();
        long total = count(User.class);
        int n = (int) total + 1;
        while (sellers < 20) {
            persistUser(n++, sellerRole, "seller"); sellers++;
        }
        while (buyers < 80) {
            persistUser(n++, buyerRole, "buyer"); buyers++;
        }
        while (sellers + buyers < MIN_ROWS) {
            persistUser(n++, buyerRole, "buyer"); buyers++;
        }
    }

    private void persistUser(int n, Role role, String kind) {
        User u = new User();
        u.role = role;
        u.username = "seed_" + kind + "_" + n;
        u.email = "seed_" + kind + "_" + n + "@fruitstore.test";
        u.passwordHash = "{noop}DemoPassword123!";
        u.fullName = (kind.equals("seller") ? "Người bán mẫu " : "Khách hàng mẫu ") + n;
        u.phone = String.format("09%08d", n);
        u.address = "Địa chỉ mẫu " + n + ", Việt Nam";
        u.active = true;
        entityManager.persist(u);
    }

    private void ensureProducts(List<Category> categories, List<User> sellers) {
        long count = count(Product.class);
        for (long i = count + 1; i <= MIN_ROWS; i++) {
            Product p = new Product();
            p.seller = sellers.get((int) ((i - 1) % sellers.size()));
            p.category = categories.get((int) ((i - 1) % categories.size()));
            p.name = "Trái cây mẫu " + i;
            p.description = "Sản phẩm demo để kiểm tra ứng dụng, mã " + i;
            p.price = BigDecimal.valueOf(15000 + (i % 40) * 2500);
            p.unit = "kg";
            p.stockQuantity = 50 + (int) (i % 100);
            p.imageUrl = "https://placehold.co/600x400?text=Fruit+" + i;
            p.status = "AVAILABLE";
            entityManager.persist(p);
        }
    }

    private void ensureOrders(List<User> buyers) {
        long count = count(Order.class);
        for (long i = count + 1; i <= MIN_ROWS; i++) {
            Order o = new Order();
            o.orderCode = "DEMO-ORDER-" + String.format("%04d", i);
            o.buyer = buyers.get((int) ((i - 1) % buyers.size()));
            o.totalAmount = BigDecimal.valueOf(30000 + (i % 50) * 5000);
            o.status = i % 4 == 0 ? "COMPLETED" : "PENDING";
            o.paymentMethod = "COD";
            o.paymentStatus = i % 4 == 0 ? "PAID" : "UNPAID";
            o.receiverName = o.buyer.fullName;
            o.receiverPhone = o.buyer.phone == null ? "0900000000" : o.buyer.phone;
            o.shippingAddress = o.buyer.address == null ? "Địa chỉ mẫu, Việt Nam" : o.buyer.address;
            o.note = "Đơn hàng dữ liệu mẫu " + i;
            entityManager.persist(o);
        }
    }

    private void ensureOrderItems(List<Order> orders, List<Product> products) {
        long count = count(OrderItem.class);
        for (long i = count; i < MIN_ROWS; i++) {
            Order o = orders.get((int) (i % orders.size()));
            Product p = products.get((int) (i % products.size()));
            OrderItem item = new OrderItem();
            item.order = o;
            item.product = p;
            item.productName = p.name;
            item.unitPrice = p.price;
            item.quantity = 1 + (int) (i % 4);
            item.subtotal = p.price.multiply(BigDecimal.valueOf(item.quantity));
            entityManager.persist(item);
        }
    }

    private void ensureInventoryLogs(List<Product> products, List<User> sellers) {
        long count = count(InventoryLog.class);
        for (long i = count; i < MIN_ROWS; i++) {
            Product p = products.get((int) (i % products.size()));
            InventoryLog log = new InventoryLog();
            log.product = p;
            log.seller = p.seller == null ? sellers.get((int) (i % sellers.size())) : p.seller;
            log.changeType = "IMPORT";
            log.quantityChange = 10 + (int) (i % 20);
            log.stockAfter = p.stockQuantity;
            log.note = "Nhật ký tồn kho mẫu " + (i + 1);
            entityManager.persist(log);
        }
    }

    private long count(Class<?> type) {
        return entityManager.createQuery("select count(e) from " + type.getSimpleName() + " e", Long.class).getSingleResult();
    }
}
