package rwa.domaci2;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletContext;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "OdabranaJelaServlet", urlPatterns = "/odabrana-jela")
public class OdabranaJelaServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setCharacterEncoding("UTF-8");
    resp.setContentType("text/html;charset=UTF-8");
    ServletContext ctx = getServletContext();
    String lozinkaFajl = (String) ctx.getAttribute("lozinkaKlijenta");
    String lozinka = req.getParameter("lozinka");
    if (lozinka == null || !lozinka.equals(lozinkaFajl)) {
      resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
      PrintWriter w = resp.getWriter();
      w.println("<!DOCTYPE html><html lang=\"sr\"><head><meta charset=\"UTF-8\"><title>Pristup</title></head><body>");
      w.println("<p>Pristup nije dozvoljen. Prosledite ispravnu lozinku kao query parametar: /odabrana-jela?lozinka=...</p>");
      w.println("</body></html>");
      return;
    }

    @SuppressWarnings("unchecked")
    List<String> dani = (List<String>) ctx.getAttribute("dani");
    @SuppressWarnings("unchecked")
    List<Map<String, String>> porudzbine = (List<Map<String, String>>) ctx.getAttribute("porudzbine");

    Map<String, Map<String, Integer>> poDanu = new HashMap<>();
    for (String dan : dani) {
      poDanu.put(dan, new HashMap<>());
    }
    synchronized (porudzbine) {
      for (Map<String, String> p : porudzbine) {
        for (String dan : dani) {
          String jelo = p.get(dan);
          if (jelo != null) {
            Map<String, Integer> m = poDanu.get(dan);
            m.put(jelo, m.getOrDefault(jelo, 0) + 1);
          }
        }
      }
    }

    PrintWriter w = resp.getWriter();
    w.println("<!DOCTYPE html><html lang=\"sr\"><head><meta charset=\"UTF-8\"><title>Odabrana jela</title></head><body>");
    w.println("<h1>Pregled porudžbina (po danima)</h1>");
    for (String dan : dani) {
      w.println("<h2>" + HtmlUtil.esc(dan) + "</h2>");
      w.println("<ul>");
      Map<String, Integer> m = poDanu.get(dan);
      if (m.isEmpty()) {
        w.println("<li>(nema porudžbina)</li>");
      } else {
        for (Map.Entry<String, Integer> e : m.entrySet()) {
          w.println(
              "<li>"
                  + HtmlUtil.esc(e.getKey())
                  + ": <strong>"
                  + e.getValue()
                  + "</strong></li>");
        }
      }
      w.println("</ul>");
    }
    w.println("<hr>");
    w.println("<form method=\"post\" action=\"odabrana-jela\">");
    w.println("<input type=\"hidden\" name=\"lozinka\" value=\"" + HtmlUtil.esc(lozinka) + "\">");
    w.println("<button type=\"submit\" name=\"akcija\" value=\"obrisi\">Obriši sve porudžbine</button>");
    w.println("</form>");
    w.println("</body></html>");
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    ServletContext ctx = getServletContext();
    String lozinkaFajl = (String) ctx.getAttribute("lozinkaKlijenta");
    String lozinka = req.getParameter("lozinka");
    if (lozinka == null || !lozinka.equals(lozinkaFajl)) {
      resp.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }
    String akcija = req.getParameter("akcija");
    if (!"obrisi".equals(akcija)) {
      resp.sendRedirect(
          req.getContextPath() + "/odabrana-jela?lozinka=" + URLEncoder.encode(lozinka, StandardCharsets.UTF_8));
      return;
    }
    @SuppressWarnings("unchecked")
    List<Map<String, String>> porudzbine = (List<Map<String, String>>) ctx.getAttribute("porudzbine");
    AtomicInteger epoha = (AtomicInteger) ctx.getAttribute("epoha");
    synchronized (porudzbine) {
      porudzbine.clear();
      epoha.incrementAndGet();
    }
    resp.sendRedirect(
        req.getContextPath() + "/odabrana-jela?lozinka=" + URLEncoder.encode(lozinka, StandardCharsets.UTF_8));
  }
}
