package ru.itmo.servlet;

import java.io.IOException;
import java.util.Set;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonReader;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import ru.itmo.model.Point;
import ru.itmo.service.GeometryService;
import ru.itmo.service.PointValidationService;

public class AreaCheckServlet extends HttpServlet {

    @Inject
    private GeometryService geometryService;

    @Inject
    private PointValidationService pointValidationService;

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json;charset=UTF-8");

        Point point;



        try (JsonReader reader = Json.createReader(request.getInputStream())) {
            JsonObject json = reader.readObject();

            point = parsePoint(json);



        } catch (JsonException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            JsonObject error = Json.createObjectBuilder()
                .add("error", "Invalid point format")
                .build();
        
            response.getWriter().write(error.toString());

            return; 
        }   

        Set<ConstraintViolation<Point>> violations = pointValidationService.validate(point);

        if (!violations.isEmpty()) {
            sendValidationError(response, violations);
            return;
        }

        boolean hit = geometryService.isHit(point);

        JsonObject resultJson = Json.createObjectBuilder()
            .add("x", point.x())
            .add("y", point.y())
            .add("r", point.r())
            .add("hit", hit)
            .build();

        response.getWriter().write(resultJson.toString());
    }

    private Point parsePoint(JsonObject json) {
        double x = readNumber(json, "x");
        double y = readNumber(json, "y");
        double r = readNumber(json, "r");
        
        return new Point(x, y, r); 
    }

    private double readNumber(JsonObject json, String name) {
        if (!(json.get(name) instanceof JsonNumber)) {
            throw new IllegalArgumentException("Invalid field: " + name);
        }

        JsonNumber number = (JsonNumber) json.get(name);

        double value = number.doubleValue();

        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Invalid Number: " + name);
        }

        return value;
    }

    private void sendValidationError(
        HttpServletResponse response,
        Set<ConstraintViolation<Point>> violations
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

        JsonObjectBuilder errors = Json.createObjectBuilder();

        for (ConstraintViolation<Point> violation : violations) {
            String field = violation.getPropertyPath().toString();

            if (field.equalsIgnoreCase("yValid")) {
                field = "y";
            }

            errors.add(field, violation.getMessage());
        }

        JsonObject resultJson = Json.createObjectBuilder()
            .add("error", "Invalid point")
            .add("violations", errors)
            .build();
    
        response.getWriter().write(resultJson.toString());
    }
}
