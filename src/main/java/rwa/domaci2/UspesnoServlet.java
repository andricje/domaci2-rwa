package rwa.domaci2;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "UspesnoServlet", urlPatterns = "/uspesno")
public class UspesnoServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setCharacterEncoding("UTF-8");
    resp.setContentType("text/html;charset=UTF-8");
    PrintWriter w = resp.getWriter();
    w.println("<!DOCTYPE html><html lang=\"sr\"><head><meta charset=\"UTF-8\"><title>Potvrda</title></head><body>");
    w.println("<h1>Porudžbina je uspešno potvrđena.</h1>");
    w.println("<p><a href=\"biraj\">Nazad na odabir</a></p>");
    w.println("</body></html>");
  }
}
