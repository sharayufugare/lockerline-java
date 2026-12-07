package com.lockerline.error;

import java.util.List;
import com.lockerline.door.SizeClass;

public class NoDoorFree extends DomainException {

    private final List<SizeClass> freeSizes;

    public NoDoorFree(String tower, SizeClass requested, List<SizeClass> freeSizes) {
        super("No free door of size " + requested + " in tower " + tower);
        this.freeSizes = freeSizes;
    }

    public List<SizeClass> getFreeSizes() {
        return freeSizes;
    }
}