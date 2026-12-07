package com.lockerline.drop;

import java.time.Instant;
import com.lockerline.door.SizeClass;

public record DropResponse(
        String parcelId,
        String tower,
        String door,
        SizeClass sizeClass,
        String flat,
        Instant droppedAt) {}