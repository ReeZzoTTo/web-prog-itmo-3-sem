package ru.itmo.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AllowedValuesValidator implements ConstraintValidator<AllowedValues, Double> {

    private double[] allowedValues;

    @Override
    public void initialize(AllowedValues annotation) {
        this.allowedValues = annotation.value();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        for (double allowedValue : allowedValues) {
            if (value == allowedValue) {
                return true;
            }
        }
        
        return false;
    }

}
