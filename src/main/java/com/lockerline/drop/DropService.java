package com.lockerline.drop;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lockerline.door.DoorRepository;
import com.lockerline.door.DoorService;
import com.lockerline.door.ResidentRepository;
import com.lockerline.error.NoDoorFree;
import com.lockerline.error.NoSuchFlat;
import com.lockerline.parcel.ParcelIds;
import com.lockerline.parcel.ParcelRepository;

@Service
public class DropService {

    private final DoorService doorService;
    private final ResidentRepository residents;
    private final DoorRepository doors;
    private final ParcelRepository parcels;
    private final Clock clock;

    public DropService(
            DoorService doorService,
            ResidentRepository residents,
            DoorRepository doors,
            ParcelRepository parcels,
            Clock clock) {
        this.doorService = doorService;
        this.residents = residents;
        this.doors = doors;
        this.parcels = parcels;
        this.clock = clock;
    }

    @Transactional
    public DropResponse drop(DropRequest request) {
        String tower = (request.tower() == null || request.tower().isBlank()) ? "A" : request.tower();
        long towerId = doorService.towerId(tower);

        if (!residents.exists(towerId, request.flat())) {
            throw new NoSuchFlat(request.flat());
        }

        DoorRepository.Row door = doors.lowestFree(towerId, request.sizeClass())
                .orElseThrow(() -> new NoDoorFree(tower, request.sizeClass(), doors.freeSizes(towerId)));

        Instant now = clock.instant();
        long parcelId = parcels.insert(towerId, request.flat(), request.sizeClass(), door.id(), now);
        doors.hold(door.id(), parcelId);

        return new DropResponse(
                ParcelIds.format(parcelId),
                tower,
                door.no(),
                door.sizeClass(),
                request.flat(),
                now);
    }
}