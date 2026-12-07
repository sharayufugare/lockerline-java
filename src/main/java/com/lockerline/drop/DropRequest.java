package com.lockerline.drop;

import com.lockerline.door.SizeClass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DropRequest(
        String tower,
        @NotNull(message = "must not be null") SizeClass sizeClass,
        @NotBlank(message = "must not be blank") String flat) {}