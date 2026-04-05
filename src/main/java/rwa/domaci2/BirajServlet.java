package rwa.domaci2;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletContext;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "BirajServlet", urlPatterns = "/biraj")
public class BirajServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setCharacterEncoding("UTF-8");
    resp.setContentType("text/html;charset=UTF-8");
    ServletContext ctx = getServletContext();
    @SuppressWarnings("unchecked")
    Map<String, List<String>> jelaPoDanu = (Map<String, List<String>>) ctx.getAttribute("jelaPoDanu");
    @SuppressWarnings("unchecked")
    List<String> dani = (List<String>) ctx.getAttribute("dani");
    AtomicInteger epoha = (AtomicInteger) ctx.getAttribute("epoha");

    HttpSession session = req.getSession(true);
    Integer se = (Integer) session.getAttribute("submitEpoha");
    int trenutna = epoha.get();
    boolean vecPorucio = se != null && se == trenutna;

    PrintWriter w = resp.getWriter();
    w.println("<!DOCTYPE html><html lang=\"sr\"><head><meta charset=\"UTF-8\"><title>Odabir jela</title></head><body>");
    w.println("<h1>Odabir jela za radnu nedelju</h1>");

    if (vecPorucio) {
      @SuppressWarnings("unchecked")
      Map<String, String> izbor = (Map<String, String>) session.getAttribute("mojaPorudzbina");
      w.println("<p>Već ste napravili porudžbinu u ovoj sesiji.</p>");
      w.println("<p>Vaša jela:</p><ul>");
      if (izbor != null) {
        for (String dan : dani) {
          w.println("<li>" + HtmlUtil.esc(dan) + ": " + HtmlUtil.esc(izbor.get(dan)) + "</li>");
        }
      }
      w.println("</ul>");
      w.println("</body></html>");
      return;
    }

    session.removeAttribute("mojaPorudzbina");
    session.removeAttribute("submitEpoha");

    w.println("<form method=\"post\" action=\"biraj\">");
    for (String dan : dani) {
      w.println("<p><label>" + HtmlUtil.esc(dan) + ":<br>");
      w.println("<select name=\"" + HtmlUtil.esc(dan) + "\" required>");
      w.println("<option value=\"\">— izaberite —</option>");
      for (String jelo : jelaPoDanu.get(dan)) {
        w.println("<option value=\"" + HtmlUtil.esc(jelo) + "\">" + HtmlUtil.esc(jelo) + "</option>");
      }
      w.println("</select></label></p>");
    }
    w.println("<p><button type=\"submit\">Potvrdi</button></p>");
    w.println("</form>");
    w.println("</body></html>");
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    ServletContext ctx = getServletContext();
    @SuppressWarnings("unchecked")
    Map<String, List<String>> jelaPoDanu = (Map<String, List<String>>) ctx.getAttribute("jelaPoDanu");
    @SuppressWarnings("unchecked")
    List<String> dani = (List<String>) ctx.getAttribute("dani");
    @SuppressWarnings("unchecked")
    List<Map<String, String>> porudzbine = (List<Map<String, String>>) ctx.getAttribute("porudzbine");
    AtomicInteger epoha = (AtomicInteger) ctx.getAttribute("epoha");

    HttpSession session = req.getSession(true);
    Integer se = (Integer) session.getAttribute("submitEpoha");
    int trenutna = epoha.get();
    if (se != null && se == trenutna) {
      resp.sendRedirect(req.getContextPath() + "/biraj");
      return;
    }

    Map<String, String> izbor = new LinkedHashMap<>();
    for (String dan : dani) {
      String v = req.getParameter(dan);
      if (v == null || v.trim().isEmpty()) {
        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Sva polja su obavezna.");
        return;
      }
      v = v.trim();
      List<String> dozvoljeno = jelaPoDanu.get(dan);
      if (!dozvoljeno.contains(v)) {
        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Nedozvoljen izbor za dan " + dan);
        return;
      }
      izbor.put(dan, v);
    }

    int ep;
    synchronized (porudzbine) {
      ep = epoha.get();
      porudzbine.add(new LinkedHashMap<>(izbor));
    }
    session.setAttribute("mojaPorudzbina", new LinkedHashMap<>(izbor));
    session.setAttribute("submitEpoha", ep);

    resp.sendRedirect(req.getContextPath() + "/uspesno");
  }
}
