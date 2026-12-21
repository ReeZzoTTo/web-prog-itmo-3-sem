package ru.itmo.service;

import jakarta.enterprise.context.ApplicationScoped;
import ru.itmo.model.Point;

@ApplicationScoped
public class GeometryService {
    
    public boolean isHit(Point point) {
        double x = point.x();
        double y = point.y();
        double r = point.r();

        boolean rectangle = (x >= -r) && (x <= 0) && (y >= 0) && (y <= r / 2);
        boolean sector = (x >= 0) && (y >= 0) && (x*x + y*y <= (r*r) / 4 );
        boolean triangle = (x >= 0) && (y <= 0) && (y >= 2*x - r);

        return rectangle || sector || triangle;
    }

}
