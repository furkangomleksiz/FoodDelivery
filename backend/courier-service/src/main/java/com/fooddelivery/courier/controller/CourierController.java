package com.fooddelivery.courier.controller;

import com.fooddelivery.courier.dto.CourierResponse;
import com.fooddelivery.courier.service.CourierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/couriers")
@Tag(name = "Couriers", description = "Courier management API")
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @GetMapping
    @Operation(summary = "Get all couriers")
    public ResponseEntity<List<CourierResponse>> getAllCouriers() {
        List<CourierResponse> couriers = courierService.getAllCouriers();
        return ResponseEntity.ok(couriers);
    }
}
