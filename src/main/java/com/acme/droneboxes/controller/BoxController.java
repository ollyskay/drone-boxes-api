package com.acme.droneboxes.controller;

import com.acme.droneboxes.dto.BoxDto;
import com.acme.droneboxes.dto.ItemDto;
import com.acme.droneboxes.dto.LoadItemsRequest;
import com.acme.droneboxes.service.BoxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
public class BoxController {

    private final BoxService boxService;

   
    @PostMapping
    public ResponseEntity<BoxDto.Response> createBox(@Valid @RequestBody BoxDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boxService.createBox(request));
    }


    @GetMapping
    public ResponseEntity<List<BoxDto.Response>> getAllBoxes() {
        return ResponseEntity.ok(boxService.getAllBoxes());
    }


    @PostMapping("/{id}/load")
    public ResponseEntity<List<ItemDto.Response>> loadBox(
            @PathVariable Long id,
            @Valid @RequestBody LoadItemsRequest request) {
        return ResponseEntity.ok(boxService.loadBox(id, request));
    }


    @GetMapping("/{id}/items")
    public ResponseEntity<List<ItemDto.Response>> getLoadedItems(@PathVariable Long id) {
        return ResponseEntity.ok(boxService.getLoadedItems(id));
    }


    @GetMapping("/available")
    public ResponseEntity<List<BoxDto.Response>> getAvailableBoxes() {
        return ResponseEntity.ok(boxService.getAvailableBoxes());
    }


    @GetMapping("/{id}/battery")
    public ResponseEntity<Map<String, Object>> getBatteryLevel(@PathVariable Long id) {
        int battery = boxService.getBatteryLevel(id);
        return ResponseEntity.ok(Map.of(
                "boxId", id,
                "batteryCapacity", battery,
                "unit", "%"
        ));
    }
}
