# CarManager

Full-stack autókölcsönző és flottakezelő alkalmazás **Spring Boot**, **Vaadin Flow**, **Angular** és **PostgreSQL**

---

## Főbb funkciók

### Adminisztrátori felület (Vaadin Flow – `http://localhost:8081`)
- **Szerepkör-alapú hozzáférés (Spring Security + BCrypt)**:
  - **Admin (`ROLE_ADMIN`)**:
    - Autók teljes körű kezelése (listázás, szűrés, létrehozás, módosítás, törlés)
    - Kategóriák és napi díjak kezelése
    - Bérlések indítása, aktív bérlések nyomon követése és járművek visszavétele automatikus végső díjszámítással
    - Szerviznapló rögzítése (autó szervizbe küldése `MAINTENANCE` státusszal)
    - Ügyfelek kezelése, törzsvásárlói (VIP) státusz beállítása
  - **Felhasználó (`ROLE_USER`)**:
    - Elérhető autók böngészése
    - Foglalások és bérlések indítása
    - Saját foglalások és bérlési előzmények megtekintése, foglalások lemondása
- **Többnyelvűség (i18n)**: Váltható magyar (`hu`) és angol (`en`) felület.

### Ügyfél webalkalmazás (Angular SPA – `http://localhost:4200`)
- Elérhető járművek böngészése és szűrése kategória alapján
- Valós idejű elérhetőség-ellenőrzés és becsült díjkalkuláció választott dátumtartományra
- Azonnali bérlés (mai kezdéssel) vagy jövőbeli foglalás leadása
- Saját foglalások és bérlések megtekintése, foglalás lemondása
- Bejelentkezés és kétnyelvű felület (`hu` / `en`)

### Üzleti szabályok
- **Ütközésvizsgálat**: Egy jármű nem foglalható és nem bérelhető olyan időszakra, amelyre már létezik aktív bérlés, foglalás, vagy amely alatt az autó szervizben (`MAINTENANCE`) van.
- **Automatikus státuszkezelés**: `AVAILABLE`, `RENTED`, `RESERVED`, `MAINTENANCE`.
- **Törzsvásárlói kedvezmény**: A törzsvásárló (`is_regular_customer = true`) ügyfelek automatikusan **20% kedvezményt** kapnak a bérleti díjból.

---

## Technológiai stack

| Réteg | Technológiák |
| --- | --- |
| **Backend** | Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation |
| **Vaadin UI** | Vaadin Flow 24.6.5 |
| **Frontend SPA** | Angular 22.3, TypeScript 6, RxJS 7.8 |
| **Adatbázis** | PostgreSQL 16 (Docker Compose) |
| **API dokumentáció** | Springdoc OpenAPI 2.8.5 (Swagger UI) |

---

## Adatbázis séma

Az adatbázis szerkezetét és a mintaadatokat az `init.sql` hozza létre az első konténerindításkor:

- `category` – Járműkategóriák és napi díjak
- `car` – Járművek (rendszám, kategória, gyártó, modell, km-óra állás, státusz)
- `customer` – Ügyfelek és törzsvásárlói (`is_regular_customer`) státusz
- `rental` – Bérlések (kezdő/záró dátum, tényleges visszavétel, végső díj)
- `reserve` – Jövőbeli foglalások
- `service_log` – Szerviznapló bejegyzések és költségek
- `app_user`, `role`, `user_role` – Felhasználói fiókok, szerepkörök és ügyfél-hozzárendelések

---

## Indítási útmutató

### Előfeltételek
- **Docker** és **Docker Compose**
- **Java 21** (JDK)
- **Maven** (3.9+)
- **Node.js** és **npm**

### 1. Adatbázis indítása
A projekt gyökerében:
```bash
docker compose up -d
```
Ez elindítja a PostgreSQL 16 adatbázist a `localhost:5432` porton (`carmanager` adatbázis, `postgres` / `postgres` hozzáférés) és lefuttatja az `init.sql` szkriptet.

### 2. Backend és Vaadin felület indítása
```bash
cd backend
mvn spring-boot:run
```
- **Vaadin alkalmazás**: `http://localhost:8081`
- **REST API alap URL**: `http://localhost:8081/api`
- **Swagger UI**: `http://localhost:8081/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8081/v3/api-docs`

### 3. Angular frontend indítása
```bash
cd frontend
npm install
npm start
```
- **Angular alkalmazás**: `http://localhost:4200`
- A fejlesztői szerver a `proxy.conf.json` alapján automatikusan továbbítja az `/api` kéréseket a `http://localhost:8081` címre.

---

## Alapértelmezett teszt fiókok

Az `init.sql` az alábbi előre létrehozott felhasználókat tartalmazza:

| Felhasználónév | Jelszó | Szerepkörök | Kapcsolt ügyfél | Törzsvásárló (VIP) |
| --- | --- | --- | --- | --- |
| `admin` | `admin` | `ROLE_ADMIN`, `ROLE_USER` | – | – |
| `user` | `user` | `ROLE_USER` | Nagy Anna (`customer_id = 1`) | Igen (20% kedvezmény) |
| `kisspeter` | `user` | `ROLE_USER` | Kiss Péter (`customer_id = 2`) | Nem |

---

## REST API végpontok

| Csoport | Metódus | Végpont | Leírás |
| --- | --- | --- | --- |
| **Auth** | `POST` | `/api/auth/login` | Bejelentkezés felhasználónévvel és jelszóval |
| **Categories** | `GET` | `/api/categories` | Összes kategória listázása |
| | `GET` | `/api/categories/{id}` | Kategória lekérdezése azonosító alapján |
| | `POST` | `/api/categories` | Új kategória létrehozása |
| | `PUT` | `/api/categories/{id}` | Kategória módosítása |
| | `DELETE` | `/api/categories/{id}` | Kategória törlése |
| **Cars** | `GET` | `/api/cars` | Autók listázása (opcionális `status`, `categoryId` szűréssel) |
| | `GET` | `/api/cars/available` | Elérhető autók listázása (opcionális `categoryId` szűréssel) |
| | `GET` | `/api/cars/{id}` | Autó részleteinek lekérdezése |
| | `GET` | `/api/cars/{id}/availability` | Elérhetőség és becsült díj ellenőrzése (`fromDate`, `toDate`, opcionális `customerId`) |
| | `POST` | `/api/cars` | Új autó felvétele |
| | `PUT` | `/api/cars/{id}` | Autó adatainak frissítése |
| | `DELETE` | `/api/cars/{id}` | Autó törlése |
| **Reservations** | `GET` | `/api/reservations` | Foglalások listázása (opcionális `customerId` szűréssel) |
| | `POST` | `/api/reservations` | Új foglalás létrehozása |
| | `DELETE` | `/api/reservations/{id}` | Foglalás lemondása (opcionális `customerId` paraméterrel) |
| **Rentals** | `GET` | `/api/rentals` | Bérlések listázása (`customerId` vagy `activeOnly=true` szűréssel) |
| | `POST` | `/api/rentals` | Bérlés indítása |
| | `PUT` | `/api/rentals/{carId}/return` | Autó visszavétele és bérlés lezárása |
