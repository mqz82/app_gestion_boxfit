package com.boxfit.api.comun;

import java.time.LocalDateTime;

public interface IClockProvider {
    LocalDateTime now();
}
