package ru.itmo.model;

import jakarta.validation.constraints.AssertTrue;
import ru.itmo.validation.AllowedValues;

public record Point(
    @AllowedValues(
        value = {-2, -1.5, -1, -0.5, 0, 0.5, 1, 1.5, 2},
        message = "Incorrect value for X"
    )
    double x,

    double y,

    @AllowedValues(
        value = {1, 1.5, 2, 2.5, 3},
        message = "Incorrect value for R"
    )
    double r
) {

    @AssertTrue(message = "Y must be in [-3; 3]")
    public boolean isYValid() {
        return y >= -3 && y <= 3;
    }

}
