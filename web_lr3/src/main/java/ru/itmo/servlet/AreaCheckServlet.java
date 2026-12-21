package ru.itmo.servlet;

import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itmo.model.Point;
import ru.itmo.service.GeometryService;

public class AreaCheckServlet extends HttpServlet {

    @Inject
    private GeometryService geometryService;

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

}
