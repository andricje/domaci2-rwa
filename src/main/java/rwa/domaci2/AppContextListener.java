package rwa.domaci2;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

  private static final List<String> DANI =
      Arrays.asList("ponedeljak", "utorak", "sreda", "cetvrtak", "petak");

  @Override
  public void contextInitialized(ServletContextEvent sce) {
    ServletContext ctx = sce.getServletContext();
    ClassLoader cl = Thread.currentThread().getContextClassLoader();
    Map<String, List<String>> jelaPoDanu = new LinkedHashMap<>();
    for (String dan : DANI) {
      jelaPoDanu.put(dan, ucitajLinije(cl, resZaDan(dan)));
    }
    ctx.setAttribute("jelaPoDanu", jelaPoDanu);
    ctx.setAttribute("dani", DANI);
    ctx.setAttribute("lozinkaKlijenta", ucitajPrvuLiniju(cl, "password.txt").trim());
    ctx.setAttribute("porudzbine", Collections.synchronizedList(new ArrayList<Map<String, String>>()));
    ctx.setAttribute("epoha", new AtomicInteger(0));
  }

  /** Ime fajla na disku; za četvrtak probaj i „četvrtak.txt“. */
  private static String resZaDan(String dan) {
    if ("cetvrtak".equals(dan)) {
      return "\u010detvrtak.txt";
    }
    return dan + ".txt";
  }

  private static List<String> ucitajLinije(ClassLoader cl, String res) {
    InputStream in = cl.getResourceAsStream(res);
    if (in == null && "\u010detvrtak.txt".equals(res)) {
      in = cl.getResourceAsStream("cetvrtak.txt");
    }
    if (in == null) {
      throw new IllegalStateException("Nedostaje resurs: " + res);
    }
    List<String> out = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
      String line;
      while ((line = br.readLine()) != null) {
        String t = line.trim();
        if (!t.isEmpty()) {
          out.add(t);
        }
      }
    } catch (Exception e) {
      throw new IllegalStateException("Greška pri čitanju: " + res, e);
    }
    return out;
  }

  private static String ucitajPrvuLiniju(ClassLoader cl, String res) {
    List<String> linije = ucitajLinije(cl, res);
    if (linije.isEmpty()) {
      throw new IllegalStateException("Prazan fajl: " + res);
    }
    return linije.get(0);
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    // ništa
  }
}
