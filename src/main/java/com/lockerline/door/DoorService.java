package com.lockerline.door;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.springframework.stereotype.Service;

import com.lockerline.error.NoSuchDoor;
import com.lockerline.error.NoSuchTower;
import com.lockerline.parcel.ParcelIds;

@Service
public class DoorService {

    private final TowerRepository towers;
    private final DoorRepository doors;
    private final Clock clock;

    public DoorService(TowerRepository towers, DoorRepository doors, Clock clock) {
        this.towers = towers;
        this.doors = doors;
        this.clock = clock;
    }

    public WallView wall(String tower, SizeClass sizeFilter, DoorState stateFilter) {
        long id = towerId(tower);
        List<WallDoor> filtered = doors.all(id).stream()
                .map(row -> new WallDoor(row.no(), row.sizeClass(), stateOf(row), parcelIdOf(row), dwellOf(row)))
                .filter(d -> sizeFilter == null || d.size() == sizeFilter)
                .filter(d -> stateFilter == null || d.state() == stateFilter)
                .toList();
        int free = (int) filtered.stream().filter(d -> d.state() == DoorState.free).count();
        return new WallView(tower, free, filtered);
    }

    public DoorDetail door(String tower, String no) {
        long id = towerId(tower);
        DoorRepository.Row row = doors.one(id, no)
                .orElseThrow(NoSuchDoor::new);
        return new DoorDetail(row.no(), row.sizeClass(), stateOf(row), parcelIdOf(row), row.flat(), dwellOf(row));
    }

    public long towerId(String tower) {
        return towers.idOf(tower).orElseThrow(NoSuchTower::new);
    }

    private static DoorState stateOf(DoorRepository.Row row) {
        return row.currentParcelId() == null ? DoorState.free : DoorState.holding;
    }

    private static String parcelIdOf(DoorRepository.Row row) {
        return row.currentParcelId() == null ? null : ParcelIds.format(row.currentParcelId());
    }

    private Long dwellOf(DoorRepository.Row row) {
        return row.droppedAt() == null ? null : Duration.between(row.droppedAt(), clock.instant()).getSeconds();
    }
}