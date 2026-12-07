package com.lockerline.drop;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
public class DropController {

    private final DropService drops;

    public DropController(DropService drops) {
        this.drops = drops;
    }

    @PostMapping("/drops")
    public ResponseEntity<DropResponse> create(@Valid @RequestBody DropRequest request) {
        DropResponse created = drops.drop(request);
        return ResponseEntity
                .created(URI.create("/parcels/" + created.parcelId()))
                .body(created);
    }
}