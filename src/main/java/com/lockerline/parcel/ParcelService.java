package com.lockerline.parcel;

import org.springframework.stereotype.Service;
import com.lockerline.error.NoSuchParcel;

@Service
public class ParcelService {

    private final ParcelRepository parcels;

    public ParcelService(ParcelRepository parcels) {
        this.parcels = parcels;
    }

    public ParcelView get(String rawId) {
        long id = ParcelIds.parse(rawId).orElseThrow(() -> new NoSuchParcel(rawId));
        ParcelRepository.Row row = parcels.findById(id).orElseThrow(() -> new NoSuchParcel(rawId));
        return new ParcelView(
                ParcelIds.format(row.id()),
                row.towerCode(),
                row.doorNo(),
                row.sizeClass(),
                row.flat(),
                row.state(),
                row.droppedAt());
    }
}