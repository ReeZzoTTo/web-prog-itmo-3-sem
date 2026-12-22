package ru.itmo.service;

import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import ru.itmo.model.Point;

@ApplicationScoped
public class PointValidationService {
    
    @Inject
    private Validator validator;

    public Set<ConstraintViolation<Point>> validate(Point point) {
        return validator.validate(point);
    } 

}
