package com.boxfit.api.comun;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class ClockProvider implements IClockProvider {
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}
