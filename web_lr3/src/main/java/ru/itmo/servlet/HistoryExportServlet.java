package ru.itmo.servlet;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HistoryExportServlet extends HttpServlet {
    
    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
    
        response.setHeader("Content-Disposition", "attachment; filename=\"history.csv\"");
        
        PrintWriter writer = response.getWriter();

        writer.println("x,y,r,hit");
        writer.println("1,0.5,2,false");
        writer.println("-1,1,2,true");
        writer.println("0,0,3,true");

    }

}
