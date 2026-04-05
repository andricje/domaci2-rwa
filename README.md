# Domaći 2 — odabir jela (Servlet API)

Web aplikacija za poručivanje obroka po danima (pon–pet): korisnik bira po jedno jelo za svaki radni dan; klijent (admin) vidi zbirne količine po danima i može obrisati sve porudžbine.

## Šta treba instalirano

- **Java 11+** (`java -version`)
- **Internet** pri prvom `./mvnw` (Maven se preuzima u `~/.m2/wrapper`)

Globalni `mvn` **nije obavezan** — u projektu je **Maven Wrapper** (`./mvnw`).

## Kako pokrenuti (preporučeno — Jetty)

U korenu projekta:

```bash
./mvnw jetty:run
```

Ostavi terminal uključen. Podrazumevani port je **8081** (ako je 8080 zauzet na mašini, izbegava se konflikt).

- Početna / odabir jela: **http://localhost:8081/domaci2-rwa/biraj**
- Uspešna potvrda (nakon slanja forme): **http://localhost:8081/domaci2-rwa/uspesno**
- Pregled za klijenta (sa lozinkom iz `password.txt`):  
  **http://localhost:8081/domaci2-rwa/odabrana-jela?lozinka=klijent123**

Zaustavljanje: **Ctrl+C** u terminalu gde radi `jetty:run`.

### Drugi port

```bash
./mvnw jetty:run -Djetty.http.port=9090
```

Zameni `9090` željenim portom u URL-u.

## Samo build WAR-a (Tomcat i sl.)

```bash
./mvnw package
```

WAR: `target/domaci2-rwa.war` — kopiraj u `tomcat/webapps/`, pokreni Tomcat.  
URL zavisi od konteksta (npr. `http://localhost:8080/domaci2-rwa/biraj` ako je WAR ime `domaci2-rwa.war`).

## Kako je urađeno (kratko)

| Deo | Uloga |
|-----|--------|
| `AppContextListener` | Pri startu učitava jela iz `.txt` fajlova po danima i lozinku iz `password.txt`, puni `ServletContext`. |
| `BirajServlet` (`/biraj`) | GET: forma sa padajućim listama za pon–pet; POST: validacija, čuvanje porudžbine u zajedničkoj listi, sesija. |
| `UspesnoServlet` (`/uspesno`) | Poruka o uspešnoj potvrdi. |
| `OdabranaJelaServlet` (`/odabrana-jela`) | Sa ispravnim `?lozinka=` prikazuje broj porudžbina po danima i jelima; POST briše sve porudžbine i povećava „epohu“ da svi ponovo mogu da biraju. |
| `src/main/resources/*.txt` | Jedna linija = jedno jelo po danu; `password.txt` — prva neprazna linija je lozinka. |

Stanje (lista porudžbina, brojač epohe) drži se u memoriji na nivou aplikacije — posle restarta servera podaci se gube.

## Kako testirati (ručno u browseru)

1. Otvori `/biraj`, za svaki dan izaberi jelo, pošalji formu — treba redirect na `/uspesno`.
2. Ponovo otvori `/biraj` u **istom** browseru (ista sesija) — treba poruka da je porudžbina već napravljena i lista tvojih jela.
3. Otvori `/odabrana-jela?lozinka=klijent123` — treba da vidiš broj porudžbina po danima (npr. posle jedne porudžbine po jednom jelu po danu).
4. Klikni **Obriši sve porudžbine** — lista se prazni; ponovo `/biraj` u istom browseru treba ponovo da pokaže formu.
5. Pogrešna lozinka: `/odabrana-jela?lozinka=pogresno` — očekuj poruku da pristup nije dozvoljen.

Za više korisnika otvori **drugi browser** ili prozor u privatnom režimu — druga sesija, druga porudžbina u zbiru na admin stranici.

## Napomena o fajlu za četvrtak

Kod prvo traži **`četvrtak.txt`** na classpath-u; ako ne postoji, koristi se **`cetvrtak.txt`** (kako je u ovom repou).
