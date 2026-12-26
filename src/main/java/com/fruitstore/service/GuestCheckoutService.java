package com.fruitstore.service;

import com.fruitstore.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class GuestCheckoutService {
    public record Line(Integer productId, Integer quantity) {}
    public record Customer(String name, String email, String phone, String address) {}
    public record Checkout(List<Line> items, Customer customer, String paymentMethod, String note) {}
    private final EntityManager em;
    public GuestCheckoutService(EntityManager em) { this.em = em; }
    private ResponseStatusException bad() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ");
    }
    private TreeMap<Integer,Integer> quantities(List<Line> lines) {
        if (lines == null || lines.isEmpty() || lines.size() > 100) throw bad();
        TreeMap<Integer,Integer> result = new TreeMap<>();
        for (Line line : lines) {
            if (line == null || line.productId() == null || line.productId() < 1 ||
                line.quantity() == null || line.quantity() < 1 || line.quantity() > 10000) throw bad();
            int quantity = result.getOrDefault(line.productId(), 0) + line.quantity();
            if (quantity > 10000) throw bad();
            result.put(line.productId(), quantity);
        }
        return result;
    }
    private Product product(int id, int quantity, boolean lock) {
        Product p = lock ? em.find(Product.class, id, LockModeType.PESSIMISTIC_WRITE) : em.find(Product.class, id);
        if (p == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        if (!"AVAILABLE".equals(p.status) || p.stockQuantity < quantity)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sản phẩm không đủ tồn kho");
        return p;
    }
    private Map<String,Object> lineView(Product p, int quantity) {
        return Map.of("productId", p.id, "name", p.name, "quantity", quantity, "price", p.price,
            "subtotal", p.price.multiply(BigDecimal.valueOf(quantity)));
    }
    @Transactional(readOnly=true)
    public Map<String,Object> quote(List<Line> lines) {
        var quantities = quantities(lines);
        var items = new ArrayList<Map<String,Object>>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : quantities.entrySet()) {
            Product p = product(entry.getKey(), entry.getValue(), false);
            var item = lineView(p, entry.getValue());
            items.add(item);
            total = total.add((BigDecimal)item.get("subtotal"));
        }
        return Map.of("items", items, "total", total, "shippingFee", 0);
    }
    private void checkText(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max) throw bad();
    }
    @Transactional
    public Map<String,Object> place(Checkout request) {
        if (request == null || request.customer() == null) throw bad();
        Customer c = request.customer();
        checkText(c.name(),150); checkText(c.email(),150); checkText(c.phone(),20); checkText(c.address(),2000);
        if (request.paymentMethod() == null || !Set.of("COD","BANK_TRANSFER").contains(request.paymentMethod())) throw bad();
        if (request.note() != null && request.note().length() > 2000) throw bad();
        var quantities = quantities(request.items());
        var products = new LinkedHashMap<Product,Integer>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : quantities.entrySet()) {
            Product p = product(entry.getKey(), entry.getValue(), true);
            products.put(p,entry.getValue());
            total = total.add(p.price.multiply(BigDecimal.valueOf(entry.getValue())));
        }
        Order order = new Order();
        order.orderCode = "FR" + UUID.randomUUID().toString().replace("-","");
        order.receiverName=c.name(); order.receiverEmail=c.email(); order.receiverPhone=c.phone();
        order.shippingAddress=c.address(); order.paymentMethod=request.paymentMethod();
        order.note=request.note(); order.totalAmount=total; order.status="CONFIRMING";
        em.persist(order);
        var items = new ArrayList<Map<String,Object>>();
        for (var entry : products.entrySet()) {
            Product p=entry.getKey(); int quantity=entry.getValue();
            p.stockQuantity -= quantity;
            OrderItem line=new OrderItem(); line.order=order; line.product=p; line.productName=p.name;
            line.unitSnapshot=p.unit; line.emojiSnapshot=p.emoji; line.unitPrice=p.price;
            line.quantity=quantity; line.subtotal=p.price.multiply(BigDecimal.valueOf(quantity));
            em.persist(line); items.add(lineView(p,quantity));
        }
        return Map.of("id",order.orderCode,"status",order.status,"items",items,"total",total,"shippingFee",0);
    }
}
