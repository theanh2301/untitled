package com.fruitstore.controller;

import com.fruitstore.service.GuestCheckoutService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/guest")
public class GuestCheckoutController {
    private final GuestCheckoutService service;
    public GuestCheckoutController(GuestCheckoutService service) { this.service = service; }
    public record Quote(List<GuestCheckoutService.Line> items) {}
    @PostMapping("/cart/quote")
    public Object quote(@RequestBody Quote request) { return service.quote(request.items()); }
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Object order(@RequestBody GuestCheckoutService.Checkout request) { return service.place(request); }
}
