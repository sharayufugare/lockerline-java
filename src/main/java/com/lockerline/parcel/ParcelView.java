package com.lockerline.parcel;

import java.time.Instant;
import com.lockerline.door.SizeClass;

public record ParcelView(
        String parcelId,
        String tower,
        String door,
        SizeClass sizeClass,
        String flat,
        String state,
        Instant droppedAt) {}