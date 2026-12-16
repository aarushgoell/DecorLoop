# DecorLoop — Spring Boot & React Learning Notes

Yeh file aapki **personal revision guide** hai. Ismein har concept ko 3 sawaalon ke hisaab se explain kiya gaya hai:
1. **Yeh kya hai?**
2. **Isko kyon use kar rahe hain?**
3. **Agar yeh na ho toh kya problem hogi?**

---

## 0. Project Foundation (Setup & Architecture)

### 0.1 Monorepo (`frontend/` + `backend/`)
- **Kya hai:** Ek hi root folder (`DecorLoop/`) ke andar React frontend aur Spring Boot backend dono alag-alag apps ke roop mein rakhe gaye hain.
- **Kyon hai:** Dono technologies independent hain (alag ports, alag dependencies, alag build tools), lekin ek repo mein rakhne se poora project ek jagah manage hota hai.

### 0.2 Maven & `pom.xml` (`backend/pom.xml`)
- **Kya hai:** Maven Java ka build aur dependency manager hai. `pom.xml` (Project Object Model) mein project ka naam, Java version (`21`), aur saari external libraries (`<dependencies>`) likhi hoti hain (jaise frontend mein `package.json`).
- **Kyon hai:**
  - `spring-boot-starter-parent`: Sabhi Spring libraries ke compatible versions khud manage karta hai.
  - `spring-boot-starter-webmvc`: Spring Boot 4.x ka web starter (Spring Boot 2/3 mein iska naam `spring-boot-starter-web` tha, jo ab deprecated hai). Iske andar **Spring MVC**, **embedded Tomcat server**, aur **Jackson (JSON converter)** ek sath milte hain.
  - `spring-boot-devtools`: Sirf local development ke liye — `.java` file save karte hi server fast restart ho jata hai.
  - **Important Rule:** Jab bhi `pom.xml` mein koi **nayi dependency** add karein (jaise `spring-boot-starter-validation`), toh server ko `Ctrl + C` se band karke `./mvnw spring-boot:run` se **dubara start** karna zaroori hota hai, kyunki DevTools sirf `.java` changes par restart karta hai, nayi JARs nahi load karta.

### 0.3 Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Kya hai:** Ek script jo exact Maven version (`3.10.2`) download karke project run kar deti hai.
- **Kyon hai:** Har developer ke laptop par globally Maven install hona zaroori nahi rehta, aur sabke paas same Maven version chalta hai.

### 0.4 Entry Point (`DecorLoopApplication.java`)
- **Kya hai:** Backend yahin `main()` method se start hota hai.
- **`@SpringBootApplication` kya karta hai:**
  1. `@Configuration`: Spring config class banata hai.
  2. `@EnableAutoConfiguration`: `pom.xml` ki dependencies dekh kar Tomcat, JSON, web stack khud set karta hai.
  3. `@ComponentScan`: `com.decorloop` aur uske andar ke saare sub-packages (`controller`, `service`, `config`, etc.) scan karke Spring Beans banata hai. Isiliye yeh file hamesha **root package (`com.decorloop`)** mein rehti hai.

### 0.5 Layered Architecture (`com.decorloop.*`)
Har layer ka sirf ek kaam (**Separation of Concerns**):

```text
React Frontend
   │  HTTP Request (JSON)
   ▼
controller/   → Sirf HTTP handle karta hai (Request lena, validate karna, Status + Response bhejna)
   │  DTO
   ▼
service/      → Asli business logic & rules yahan rehte hain
   │  Entity / Model
   ▼
repository/   → Sirf Database queries (CRUD) handle karega (future)
```

- `dto/`: API Request aur Response ke objects.
- `entity/`: Core domain models / database tables (aur fixed domain enums jaise `KitCategory`).
- `config/`: App-level settings classes (jaise CORS).
- `exception/`: Custom exceptions aur global error handler (`@RestControllerAdvice`).
- `util/`: Chote stateless helper functions.

---

## 1. Frontend Connection & CORS

### 1.1 `HealthController.java` (`@RestController`)
- **Kya hai:** Backend ka pehla test endpoint (`GET /api/v1/health`).
- **Kyon hai:**
  - `@RestController` = `@Controller` + `@ResponseBody` → Spring ko batata hai ki HTML page nahi, seedha **JSON data** return karna hai.
  - `@RequestMapping("/api/v1/health")`: URL path aur API versioning (`/v1/`) set karta hai.
  - `ResponseEntity<Map<String, Object>>`: Data ke sath exact HTTP Status Code (`200 OK`) control karne deta hai. (Generic type `<...>` lagana Java compiler ki raw-type warning se bachata hai.)

### 1.2 `WebConfig.java` — CORS Kya Hai & Kyon Zaroori Hai?
- **Kya hai:** Cross-Origin Resource Sharing (`WebMvcConfigurer` → `addCorsMappings`).
- **Kyon hai:** React `http://localhost:5173` par chalta hai aur Spring Boot `http://localhost:8080` par. Port alag hone ki wajah se browser inhe **do alag origins** maanta hai aur security ke liye React ko backend call karne se block kar deta hai (**CORS Error**).
- **Kya karta hai:** Backend explicitly browser ko bolta hai ki `http://localhost:5173` se `/api/**` par aane wali `GET`, `POST`, `PUT`, `DELETE`, `PATCH`, `OPTIONS` requests allowed hain.

### 1.3 React + Vite Basics (`frontend/`)
- **`index.html` → `src/main.jsx` → `src/App.jsx`:** React ek Single Page Application (SPA) hai. `main.jsx` HTML ke `#root` div mein `<App />` render karta hai.
- **`.env` + `VITE_` prefix:** Vite sirf `VITE_` se start hone wale environment variables (`VITE_API_BASE_URL`) ko hi frontend JS (`import.meta.env.VITE_...`) mein expose karta hai, taaki secrets leak na hon.
- **`services/apiClient.js`:** API calls ko UI components se alag rakhne ke liye.
  - `async / await` + `fetch()`: Network request asynchronous hoti hai; `await` bina browser freeze kiye response ka wait karta hai.
  - `if (!response.ok)` check isliye lagate hain kyunki `fetch()` HTTP `404` ya `500` par khud error throw nahi karta.
- **`useState` & `useEffect` (`App.jsx`):**
  - `useState`: Component ki memory — jab state change hoti hai, React UI ko automatically re-render karta hai.
  - `useEffect(..., [])`: Component screen par aate hi side-effects (jaise backend call) chalane ke liye. Empty array `[]` ka matlab hai sirf **ek baar** first load par chalao (varna infinite API loop lag jayega).

---

## 2. Step 1 & 4 — DTOs (`DecorKitResponse` & `CreateDecorKitRequest`)

### 2.1 DTO (Data Transfer Object) Kyon Banate Hain?
- **Kya hai:** Simple data-carrier classes jo API se data bhejne (`Response`) aur lene (`Request`) ke kaam aati hain.
- **Request aur Response DTO alag kyon?**
  - `DecorKitResponse` mein `Long id` hota hai (client ko dikhane ke liye).
  - `CreateDecorKitRequest` mein `id` **nahi** hota — kyunki ID user nahi bhejta, **backend khud generate karta hai** (taaki koi fake/duplicate ID na bhej sake).
- **Future Benefit:** Database entities mein sensitive fields (jaise `passwordHash`) ho sakti hain — DTO sirf wahi fields expose karta hai jo frontend ko chahiye.

### 2.2 Java `record` Kyon Use Kiya?
- **Kya hai:** Java ka concise syntax jo immutable data class ek hi jagah bana deta hai (constructor, getters like `kit.title()`, `equals`, `hashCode`, `toString` sab automatically milte hain).
- **Agar na use karte:** Har DTO mein 40–50 lines ka boilerplate code likhna padta.

### 2.3 `BigDecimal` Kyon, `double` Kyon Nahi?
- **Kya hai:** Exact decimal math ke liye Java class (`java.math.BigDecimal`).
- **Kyon:** `double` / `float` mein binary floating-point rounding errors aate hain (jaise `0.1 + 0.2 = 0.30000000000000004`). Paiso (rental price, deposit, commission) ke liye industry mein hamesha `BigDecimal` (String constructor `new BigDecimal("1200.00")` ke sath) use karte hain.

---

## 3. Step 2 — Service Layer (`DecorKitService.java`)

### 3.1 `@Service` aur Spring Bean (IoC Container)
- **Kya hai:** `@Service` Spring ko batata hai ki is class mein business logic hai aur app start hote hi iska **ek object ("Bean")** Spring ke IoC Container mein bana kar rakh lo.
- **Kyon:** Baar-baar `new DecorKitService()` nahi banana padta, aur Controller ko jab zaroorat hogi Spring khud yeh object inject kar dega.

### 3.2 `List` vs `ArrayList` (Program to an Interface)
- Field declaration mein `private final List<DecorKitResponse> kits = new ArrayList<>();` likhna best practice hai.
- **Kyon:** `List` ek contract (interface) hai; future mein implementation badal kar `CopyOnWriteArrayList` karne par baaki code nahi tootega.

### 3.3 `List.copyOf(kits)` aur `Optional<DecorKitResponse>`
- **`List.copyOf(kits)`:** Unmodifiable copy return karta hai taaki controller ya koi bahari code galti se service ki internal list ko `add`/`remove` na kar sake.
- **`Optional<T>`:** "Item mila ya nahi mila" ko safely represent karta hai (`NullPointerException` se bachata hai).

### 3.4 `AtomicLong` (Thread-Safe ID Counter)
- **Kya hai:** `java.util.concurrent.atomic.AtomicLong` (`idCounter.getAndIncrement()`).
- **Kyon:** Web server par multiple requests alag threads par ek sath chal sakti hain. Normal `long++` mein race condition (duplicate ID) aa sakti hai; `AtomicLong` har call par guaranteed unique number deta hai.

---

## 4. Step 3 & 5 — Controller Layer (`DecorKitController.java`)

### 4.1 Constructor Injection (Dependency Injection)
```java
private final DecorKitService decorKitService;

DecorKitController(DecorKitService decorKitService) {
    this.decorKitService = decorKitService;
}
```
- **Kya hai:** Controller apni dependency (`DecorKitService`) khud `new` karne ke bajaye constructor se maangta hai, aur Spring khud `@Service` bean pass kar deta hai.
- **Field `@Autowired` ke bajaye Constructor Injection kyon?**
  - Field `final` reh sakti hai (immutable & safe).
  - Unit testing mein mock service pass karna bahut aasan hota hai.
  - Agar dependency missing ho toh app start hote hi turant error pakad mein aa jata hai.

### 4.2 `@PathVariable`, `@RequestParam`, `@RequestBody`, aur HTTP Status Codes
- **`@GetMapping("/{id}")` + `@PathVariable Long id`:** URL path se dynamic value (`/kits/1`) extract karta hai.
- **`@RequestParam(required = false)`:** URL ke optional query parameters (`/kits?city=Jaipur&category=BIRTHDAY`) accept karne ke liye. `required = false` lagane se agar user parameter na bheje toh value `null` aati hai (error nahi aata).
- **`@PostMapping` + `@RequestBody`:** Request ki JSON body ko Java DTO (`CreateDecorKitRequest`) mein convert karta hai.
- **Status Codes:**
  - `200 OK`: Read (`GET`) successful.
  - `201 Created` (`HttpStatus.CREATED`): Naya resource create (`POST`) successful.
  - `404 Not Found`: Requested ID exist nahi karti.

---

## 5. Step 6 — Input Validation & Enum (`KitCategory`)

### 5.1 Bean Validation (`spring-boot-starter-validation` + `@Valid`)
- **Kya hai:** Controller ke gate par hi invalid input reject karne ka standard tareeka.
- **Kyon:** Bina validation ke koi bhi empty title `""` ya negative price `-500` save kar sakta hai.
- **Annotations:**
  - `@NotBlank`: Sirf `String` ke liye (`null`, `""`, aur `"   "` spaces teeno reject).
  - `@NotNull`: Objects, `BigDecimal`, aur **Enums** ke liye (`null` reject).
  - `@Positive`: Number strictly `> 0` hona chahiye (`pricePerDay`).
  - `@PositiveOrZero`: Number `>= 0` hona chahiye (`securityDeposit`).
  - `@Valid`: Controller parameter (`@Valid @RequestBody ...`) par lagana **compulsory** hai, warna DTO ke rules check hi nahi honge!

### 5.2 `enum KitCategory` (`entity/KitCategory.java`)
- **Kya hai:** Allowed categories ki fixed list (`BIRTHDAY`, `ANNIVERSARY`, `BABY_SHOWER`).
- **Kyon:** `String` rakhne par typos (`"birthday"`, `"bday"`, `"xyz"`) aa sakte hain. `enum` **type-safety** deta hai — sirf valid values hi accept hoti hain.
- **Important Rule:** Enum par `@NotBlank` **nahi** lagate (`UnexpectedTypeException` aata hai) — hamesha **`@NotNull`** lagate hain!
- **Java Naming Rule:** Enum/Class ka naam hamesha Capital letter (**PascalCase**) se hota hai (`KitCategory.java`).

---

## 6. Step 7A (Current Step) — Global Exception Handling (`@RestControllerAdvice`)

### 6.1 Problem Kya Hai?
- Jab `@Valid` fail hota hai (ya galat JSON / galat enum aata hai), toh Spring Boot ka default error response ek bada ugly JSON aur poora Java stack trace bhej deta hai.
- Production apps mein kabhi stack trace client ko nahi dikhate — aur React frontend ko field-wise clean error messages chahiye hote hain.

### 6.2 `@RestControllerAdvice` & `@ExceptionHandler`
- **`@RestControllerAdvice`:** Poore app ke saare controllers ke liye ek **central error-handling class** (`GlobalExceptionHandler.java` in `exception/`). Har controller mein `try-catch` likhne ki zaroorat khatam ho jati hai.
- **`@ExceptionHandler(MethodArgumentNotValidException.class)`:** Jab bhi `@Valid` fail ho, Spring automatically is method ko call karta hai — jahan hum `ApiErrorResponse` DTO mein clean status (`400`), message, aur `fieldErrors` map return karte hain.
- **`@ExceptionHandler(HttpMessageNotReadableException.class)`:** Jab request ki JSON body toot-phoot ho (malformed JSON) ya koi invalid `enum` value bheji jaaye (jaise `"category": "PIZZA"` in `POST` body), toh Jackson parsing ke time yeh exception throw hoti hai.
- **SLF4J `Logger` (`LoggerFactory.getLogger(...)`):** Production mein kabhi `System.out.println()` use nahi karte — `log.warn(...)` / `log.error(...)` use karte hain kyunki ismein timestamp, thread name, log level (`INFO/WARN/ERROR`), aur log file rotation support hota hai.

---

## 7. Step 7B — Query Filtering (`@RequestParam`)

### 7.1 Yeh Kya Hai aur Kyon Use Kar Rahe Hain?
- **Kya hai:** URL mein `?` ke baad aane wale optional key-value parameters (e.g. `GET /api/v1/kits?city=Jaipur&category=BIRTHDAY`) ko Spring **`@RequestParam`** se read karta hai.
- **Kyon use karte hain:** Real marketplace mein hazaron kits hoti hain. Saara data frontend (React) par bhejkar filter karna slow aur unscalable hota hai — isliye **location (`city`) aur `category` filtering backend par** karte hain.
- **Agar yeh na ho toh:** Customer ko Jaipur ki birthday kit dhoondhne ke liye poore India ki wedding/anniversary kits download karni padengi.

### 7.2 `@PathVariable` vs `@RequestParam` (Interview Classic)
| Feature | `@PathVariable` | `@RequestParam` |
| :--- | :--- | :--- |
| **URL Format** | `/api/v1/kits/{id}` (`/kits/1`) | `/api/v1/kits?city=Jaipur&category=BIRTHDAY` |
| **Use Case** | Ek specific resource identify karne ke liye | List ko filter, search, ya sort karne ke liye |
| **Optional?** | Generally mandatory | `required = false` se easily optional (`null` milta hai) |

### 7.3 Filtering Edge Cases (Industry Best Practices)
1. **Null & Blank Check (`city != null && !city.isBlank()`):** Agar client `?city=` (empty string) bhej de toh `city` `null` nahi hogi — bina `isBlank()` check ke `0` results aayenge.
2. **Case-Insensitive + Trim (`equalsIgnoreCase(city.trim())`):** User `?city=jaipur` ya `?city= jaipur ` bheje tab bhi `"Jaipur"` match hona chahiye.
3. **Enum in `@RequestParam`:** `@RequestParam(required = false) KitCategory category` likhne par Spring URL string ko khud `KitCategory` enum mein convert kar deta hai.

---

## 8. Step 8 — Custom Exceptions & Complete Error Handling

### 8.1 `HttpMessageNotReadableException` vs `MethodArgumentTypeMismatchException` (Interview Classic)
| Exception | Kab aati hai? | Example |
| :--- | :--- | :--- |
| **`HttpMessageNotReadableException`** | Jab `@RequestBody` (JSON) toot-phoot ho ya body mein galat `enum` ho | `POST /kits` mein `"category": "PIZZA"` |
| **`MethodArgumentTypeMismatchException`** | Jab `@RequestParam` ya `@PathVariable` galat type/enum ka ho | `GET /kits?category=PIZZA` ya `GET /kits/abc` (`id` Long hai) |

- Dono client ki galti hain, isliye dono par **`400 Bad Request`** return karna chahiye.

### 8.2 Custom `ResourceNotFoundException` (`404` JSON Body ke liye)
- **Kya hai:** `exception/` package mein ek custom class `ResourceNotFoundException extends RuntimeException`.
- **Kyon use karte hain:**
  - `ResponseEntity.notFound().build()` khali body deta hai; frontend ko samajh nahi aata *kya* nahi mila.
  - Service layer mein jab ID na mile, toh `throw new ResourceNotFoundException(...)` karte hain, aur `GlobalExceptionHandler` usse pakad kar `404 Not Found` + `ApiErrorResponse` JSON bhej deta hai.
- **Interview Question: `RuntimeException` (Unchecked) kyon, `Exception` (Checked) kyon nahi?**
  1. Har method par `throws ...` likhne ka clutter nahi hota.
  2. Spring ka `@Transactional` by default **sirf `RuntimeException` par database rollback** karta hai, checked `Exception` par nahi!

### 8.3 Sneak Peek: Spring Singleton Bean & Thread-Safety Bug
- Spring ke `@Service` / `@RestController` beans **by default Singleton** hote hain (poori app mein sirf 1 object, jise hazaron concurrent user threads ek sath use karte hain).
- Isiliye `ArrayList` (non-thread-safe) par ek sath `add()` aur `stream()` chalne par `ConcurrentModificationException` aa sakta hai — jise hum next step mein thread-safe collection (`ConcurrentHashMap` / `CopyOnWriteArrayList`) se fix karenge.




---

## 9. Step 9 — Real Database Setup (PostgreSQL + JPA + Flyway)

### 9.1 Spring Data JPA + Hibernate Kya Hai?
- **Kya hai:**
  - **JPA (Jakarta Persistence):** Ek Java specification jo Java objects (`@Entity`) ko SQL tables se map karti hai (ORM — Object-Relational Mapping).
  - **Hibernate:** JPA ko chalane wala engine.
  - **Spring Data JPA:** Aapko `JpaRepository` deta hai jisse bina SQL likhe `save()`, `findById()`, `findAll(Pageable)` mil jate hain.
- **Kyon use karte hain:** Har table ke liye manually JDBC connections aur `ResultSet` parsing code nahi likhna padta.

### 9.2 Flyway Migrations (`ddl-auto=validate`) vs `ddl-auto=update` (Most Important Industry Rule!)
- **Tutorials mein kya galat dikhate hain:** `spring.jpa.hibernate.ddl-auto=update` (Hibernate khud tables banata/badalta hai).
- **Production mein `ddl-auto=update` kyon BAN hota hai?**
  - Purane columns delete nahi karta, data loss/corruption ka risk rehta hai, aur team mein DB schema changes ka koi SQL history track nahi rehta.
- **Industry Standard:**
  1. **`db/migration/V1__create_decor_kits_table.sql`** jaise versioned SQL scripts **Flyway** ke through chalao (naming rule: `V<number>__<description>.sql` — **double underscore `__`**!). Flyway `flyway_schema_history` table mein track rakhta hai ki kaunsi migration chal chuki hai.
  2. **`spring.jpa.hibernate.ddl-auto=validate`** rakho — app start hote hi Hibernate verify karta hai ki aapki Java `@Entity` aur PostgreSQL table 100% match karti hain (mismatch ho toh app start hone se pehle hi fail ho jati hai!).

### 9.3 `spring.jpa.open-in-view=false`
- **Kya hai:** Default `true` hone par DB session Controller/JSON serialization tak khula rehta hai, jisse hidden/slow queries (`N+1` problem) Controller mein chupke se chalti hain.
- **Industry Standard:** `false` rakhna — taaki saara data fetching strictly `Service` layer ke andar hi ho.

### 9.4 Spring Boot 4.x Starters & Env Vars
- Spring Boot 4.2.0 mein Flyway ka dedicated starter **`spring-boot-starter-flyway`** + PostgreSQL ke liye **`flyway-database-postgresql`** lagta hai.
- `application.properties` mein `${DB_URL:...}`, `${DB_USER:...}`, `${DB_PASSWORD:...}` syntax se local default ke sath production mein environment variables inject kiye ja sakte hain (kabhi real production passwords Git mein commit nahi karte!).

### 9.5 HikariCP Connection Pooling (`HikariPool-1` in logs)
- **Kya hai:** Spring Boot ka default high-speed **Database Connection Pool** (startup logs mein `HikariPool-1` dikhta hai).
- **Kyon use karte hain:** Har HTTP request par PostgreSQL ke sath naya TCP connection banana aur band karna bahut slow (expensive) hota hai. HikariCP startup par hi connections ka ek pool (default 10) ready rakhta hai aur requests ko reuse karwata hai — isse app super fast chalti hai.

---

## 10. Step 10A — JPA `@Entity` & `JpaRepository`

### 10.1 `@Entity` Class `record` Kyon Nahi Ho Sakti?
- DTO (`DecorKitResponse`) immutable `record` hota hai, lekin JPA `@Entity` (`DecorKit`) ek **normal class** hoti hai jisme **`protected DecorKit() {}`** (no-arg constructor) zaroori hota hai.
- **Kyon?** Hibernate reflection aur lazy proxy subclasses banata hai, jo `final` classes (`record`) par kaam nahi karte. Constructor ko `protected` rakhne se Hibernate usko call kar sakta hai, par aapka code galti se empty/invalid object nahi banata.

### 10.2 `@Enumerated(EnumType.STRING)` — Kabhi `ORDINAL` Nahi!
- **Trap:** Default `@Enumerated` enum ko number (`0`, `1`, `2` = `EnumType.ORDINAL`) ke roop mein save karta hai. Agar kal `KitCategory` ke beech mein nayi value add hui toh saare purane DB rows galat category dikhane lagengi!
- **Rule:** Hamesha **`@Enumerated(EnumType.STRING)`** lagayein taaki DB mein `"BIRTHDAY"`, `"ANNIVERSARY"` text save ho.

### 10.3 `@GeneratedValue(strategy = GenerationType.IDENTITY)` & `@PrePersist` / `@PreUpdate`
- **`GenerationType.IDENTITY`:** PostgreSQL ki `GENERATED BY DEFAULT AS IDENTITY` column se DB khud unique ID generate karta hai. (Pehle hum in-memory `AtomicLong` use karte the — ab DB concurrency aur uniqueness khud sambhalta hai!)
- **`precision = 10, scale = 2`:** `BigDecimal` ko SQL `NUMERIC(10, 2)` se match karta hai (total 10 digits, decimal ke baad 2 digits — e.g. `12345678.90`).
- **`updatable = false` (`createdAt` par):** Ek baar row insert ho jaaye toh future `UPDATE` SQL queries kabhi `created_at` ko overwrite nahi karengi.
- **`@PrePersist` & `@PreUpdate`:** Row insert hone se pehle `createdAt`/`updatedAt` aur update hone par `updatedAt` automatically set ho jate hain — developer ko har jagah `Instant.now()` manually set nahi karna padta.

### 10.4 `JpaRepository` Interface Kaise Kaam Karti Hai (No Implementation Class?!)
- **Interview Classic:** *"Jab `DecorKitRepository` ek `interface` hai aur humne koi class nahi likhi, toh `save()` aur `findById()` chalta kaise hai?"*
- **Answer (Dynamic Proxy):** App start hote hi Spring Data JPA runtime par ek **Dynamic Proxy Class** (`SimpleJpaRepository`) khud generate karta hai jo saare CRUD methods implement karti hai, aur uska Bean IoC Container mein register kar deti hai.
- **`<DecorKit, Long>` ka matlab:** Pehla type (`DecorKit`) batata hai kis `@Entity` table ke liye repo hai; doosra type (`Long`) us entity ke `@Id` primary key ka data type batata hai.
- **`JpaSpecificationExecutor<DecorKit>`:** Optional multi-field filters (`city`, `category`, future mein `minPrice`, `maxPrice`) ko cleanly dynamic SQL `WHERE` clauses mein badalne ka industry-standard tareeka hai (bina 10 alag `findBy...` methods banaye!).

---

## 11. Step 10B — Service Layer ko PostgreSQL se Connect Karna

### 11.1 Entity vs DTO Separation (Service Boundary Rule)
- **Rule:** Controller ko kabhi direct `@Entity` (`DecorKit`) return nahi karte — Service layer `DecorKit` entity ko DB se laati hai aur **`DecorKitResponse` DTO** mein convert karke Controller ko deti hai.
- **Kyon:** `open-in-view=false` hone par Controller mein DB session band ho chuka hota hai, aur DTO API contract ko DB table structure se decoupled rakhta hai.

### 11.2 PostgreSQL `NULL` Parameter Trap vs `Specification`
- **Real Production Bug:** Agar aap `@Query` JPQL mein `WHERE (:city IS NULL OR LOWER(k.city) = LOWER(:city))` likho aur `city = null` pass karo, toh PostgreSQL error de sakta hai: *"ERROR: could not determine data type of parameter"*.
- **Clean Solution (`Specification<DecorKit>`):** `JpaSpecificationExecutor` ke sath aap JPA Criteria (`root`, `query`, `cb` = `CriteriaBuilder`) se sirf wahi `Predicate` (`WHERE` conditions) list mein add karte ho jo non-null/non-blank hain:
  - City filter: `cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase())`
  - Category filter: `cb.equal(root.get("category"), category)`
  - Combine: `cb.and(predicates.toArray(Predicate[]::new))`
  - SQL ekdam clean banta hai (`SELECT * FROM decor_kits` jab koi filter na ho, aur exact `WHERE` jab filters hon!).

### 11.3 `@Transactional` & `readOnly = true` (Service Layer Standard)
- **`@Transactional` (Write methods par):** Method ke andar ke saare DB operations ko **ek atomic unit** bana deta hai — agar beech mein koi `RuntimeException` aaye toh DB automatically **rollback** kar deta hai (aadha-adhoora data save nahi hota).
- **`@Transactional(readOnly = true)` (Read methods par — `getKits`, `getKitById`):**
  - **Kyon?** Hibernate ko pata rehta hai ki aap kuch modify nahi karoge, isliye wo **Dirty Checking** (objects ke purane vs naye snapshots compare karna) skip kar deta hai — memory aur CPU bachta hai!
- **Spring vs Jakarta `@Transactional` (Interview Trap):** Hamesha `org.springframework.transaction.annotation.Transactional` import karein, `jakarta.transaction.Transactional` nahi — kyunki `readOnly = true` aur `propagation` options sirf Spring ke `@Transactional` mein milte hain!

### 11.4 `toResponse(DecorKit)` Mapper Helper & `this::toResponse`
- **Pehle sawaal: Entity ko DTO mein convert karna hi KYON padta hai?**
  1. `DecorKit` database table ka object hai (kal ismein `seller` relation, `deletedAt`, internal audit fields hongi). Agar seedha Entity return karoge toh internal DB structure/fields leak ho jayengi aur Jackson lazy relationships par crash (`LazyInitializationException`) kar sakta hai!
  2. `DecorKitResponse` API ka safe envelope hai — DB schema badalne par bhi frontend ka JSON contract stable rehta hai.
- **Helper (`private DecorKitResponse toResponse(DecorKit kit)`) kyon?** `getKits`, `getKitById`, `createKit`, `updateKit` har jagah same 6-line `new DecorKitResponse(...)` likhne se code duplicate hota hai (**DRY Principle**).
- **`stream().map(this::toResponse)` kya hai?** Yeh Java Method Reference hai — `kit -> this.toResponse(kit)` lambda ka short syntax. Stream mein har `DecorKit` object ko `toResponse()` mein pass karke `DecorKitResponse` mein badal deta hai!

---

## 12. Step 11 — Full CRUD (`PUT` Update & `DELETE`) + JPA Dirty Checking

### 12.1 Separate `UpdateDecorKitRequest` DTO Kyon?
- **Sawaal:** Jab `CreateDecorKitRequest` aur `UpdateDecorKitRequest` ki fields abhi same lagti hain, toh alag DTO kyon banayein?
- **Kyon:** Real marketplace mein Create aur Update ke rules aage alag hote hain (jaise kit create hone ke baad `sellerId` ya `category` change allow nahi karni, ya partial fields update karni hain). Alag DTO rakhne se ek API badalne par doosri nahi toot-ti.

### 12.2 JPA Dirty Checking (Top Interview Concept!)
- **Kya hai:** Jab `@Transactional` method ke andar aap `kitRepository.findById(id)` se entity laate ho, toh wo Hibernate ke **Persistence Context (Managed State)** mein rehti hai.
- **Kyon zaroori hai:** Jab aap setters (`kit.setTitle(...)`, `kit.setPricePerDay(...)`) chalate ho, toh transaction commit hote waqt Hibernate purane aur naye values compare karke **khud `UPDATE decor_kits SET ...` SQL chala deta hai** — aur `@PreUpdate` khud `updated_at` update kar deta hai!

### 12.3 `DELETE /api/v1/kits/{id}` — Silent `deleteById` Trap & `204 No Content`
- **Spring Data JPA Trap:** Agar ID `999` database mein exist nahi karti aur aap seedha `kitRepository.deleteById(999L)` call karo, toh Spring Data JPA 3+/4+ **koi error throw nahi karta** — client ko lagega kit delete ho gayi jabki wo kabhi thi hi nahi!
- **Industry Solution:** Pehle `findById(id)` (ya `existsById(id)`) check karke missing hone par **`ResourceNotFoundException`** (`404`) throw karo, tabhi delete karo!
- **HTTP `204 No Content` (`ResponseEntity.noContent().build()`):** Jab delete successful ho aur response body mein kuch return na karna ho, toh industry mein `200 OK` ke bajaye `204 No Content` return karte hain.

### 12.4 Existence Check Controller mein Nahi, Service mein Kyon? (Architecture Rule)
- **Galat Approach:** Controller mein pehle `service.getKitById(id)` call karna aur phir `service.updateKit(id, req)` call karna.
- **Sahi Approach (`Service` ke andar single `findById().orElseThrow(...)`):**
  1. **No Double DB Query:** `updateKit` ko waise bhi DB se `DecorKit` entity laani hi hai — usi ek `SELECT` mein missing hone par `ResourceNotFoundException` throw ho jati hai (2 queries nahi chaltin).
  2. **Single Transaction Safety:** Controller mein 2 calls alag-alag DB transactions banati hain (beech mein race condition ho sakti hai). Service mein ek `@Transactional` ke andar check + update atomic rehta hai.
  3. **Thin Controller & Reusability:** Business validation Service ki zimmedari hai, taaki koi doosri Service bhi `updateKit` call kare toh rule bypass na ho.

### 12.5 `ResponseEntity<Void>` & `void` Service Methods (`DELETE` Best Practice)
- **`void` vs `return null`:** Jab kisi service method (`deleteKit`) ka kaam sirf delete karna ho aur wapas koi data nahi bhejna ho, toh return type **`void`** rakho — `return null` likhne se callers confuse hote hain.
- **`ResponseEntity<Void>` kyon?** Java generics (`ResponseEntity<T>`) mein primitive `void` nahi chal sakta, isliye **`Void` (capital V)** use karte hain — yeh API contract ko batata hai ki body empty hogi.
- **`ResponseEntity.noContent().build()`:** `.build()` koi argument nahi leta kyunki `204 No Content` ka matlab hi empty response body hota hai — pehle `service.deleteKit(id);` call karo, phir `return ResponseEntity.noContent().build();`.

---

## 13. Step 12 — Pagination, Sorting, Search & Query Optimization

### 13.1 Pagination & Sorting (`Pageable`) Kyon Zaroori Hai?
- **Problem:** Agar DB mein 50,000 kits hain aur `GET /api/v1/kits` `List` return kare, toh server poori table RAM mein load karega (**OutOfMemoryError / Slow API**).
- **Solution (`Pageable`):** Spring Data JPA automatically URL params (`?page=0&size=10&sort=pricePerDay,asc`) ko `Pageable` object mein convert karta hai aur SQL mein `LIMIT` + `OFFSET` + `ORDER BY` chalata hai.
- **DoS Protection (`max-page-size`):** `application.properties` mein `spring.data.web.pageable.max-page-size=50` lagane se koi hacker `?size=999999` bhejkar server crash nahi kar sakta.
- **Deterministic Sorting (`@PageableDefault`):** Controller mein `@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable` lagana zaroori hai — bina `ORDER BY` ke PostgreSQL har query par alag order mein rows de sakta hai, jisse Page 1 ka item Page 2 mein repeat ya miss ho sakta hai!

### 13.2 `Page<T>` vs `Slice<T>` & `PagedResponse<T>` (Interview Classic!)
| Type | Extra `COUNT(*)` Query? | Kab use karein? |
| :--- | :--- | :--- |
| **`Page<T>`** | Haan (1 extra `COUNT` query) | Jab UI mein total pages (`Page 1 of 10`) dikhane hon |
| **`Slice<T>`** | Nahi (`size + 1` rows fetch karke `hasNext` batata hai) | Infinite scroll ("Load More") ke liye (faster!) |

- **Custom `PagedResponse<T>` Record Kyon?** Spring `PageImpl` ko seedha JSON mein serialize karne par unstable JSON structure ki warning deta hai. `PagedResponse<T>` (`content`, `page`, `size`, `totalElements`, `totalPages`, `last`) frontend ko clean aur stable contract deta hai.
- **Common Trap (`page.map(...)` vs `page.stream().map(...)`):** `Page<T>` ke paas `Optional` ki tarah apna khud ka `.map(this::toResponse)` method hota hai — agar `.stream()` laga doge toh pagination metadata (`totalPages`, `totalElements`) kho kar `Stream` ban jayega! Isliye seedha `kitRepository.findAll(spec, pageable).map(this::toResponse)` likhte hain.

### 13.3 Keyword Search (`LIKE`) & PostgreSQL Expression Indexes (Query Optimization)
- **Keyword Search (`Specification`):** `cb.like(cb.lower(root.get("title")), "%" + search.trim().toLowerCase() + "%")` SQL mein `LOWER(title) LIKE '%balloon%'` chalata hai.
- **PostgreSQL Expression Index Trap:** Kyonki hum query mein `LOWER(city)` use karte hain, ek normal `CREATE INDEX ON decor_kits(city)` kaam **nahi** karega — PostgreSQL ko **`CREATE INDEX idx_decor_kits_city_lower ON decor_kits (LOWER(city))`** chahiye hota hai taaki Sequential Scan ki jagah fast Index Scan chale!

### 13.4 Safe Sorting (`PropertyReferenceException`) & `V2` Index Migration
- **Problem:** Agar client `?sort=hackerField,asc` bhej de (jo field `DecorKit` entity mein exist hi nahi karti), toh Spring Data **`PropertyReferenceException`** (`org.springframework.data.core.PropertyReferenceException` in Spring Boot 4.x) throw karta hai.
- **Kyon handle karte hain:** Bina `@ExceptionHandler` ke yeh `500 Internal Server Error` ban jata hai, jabki galti client ke query param ki hai (`400 Bad Request`).
- **Logging & Security Rule (4xx vs 5xx):** Client mistakes (`400`, `404`) par hamesha `log.warn(...)` lagayein (`log.error` + stack trace nahi, warna monitoring alerts trigger hongi), aur error message mein internal class name (`ex.getMessage()`) ke bajaye sirf `ex.getPropertyName()` dikhayein!
- **Database Indexes (`V2__add_decor_kits_indexes.sql`):**
  - `LOWER(city)` index → city filter fast karne ke liye.
  - `(category)` index → category filter fast karne ke liye.
  - `(created_at DESC)` index → default `@PageableDefault(sort = "createdAt", direction = DESC)` bina poori table memory mein sort kiye fast page return karne ke liye!

---

## 14. Step 13 — Multi-Entity Relationships (`User` ↔ `DecorKit`)

### 14.1 Foreign Key & Safe Flyway Migration (`V3`)
- **Kyon:** Abhi `decor_kits` orphan hai — pata hi nahi kit kis Seller ki hai. Real marketplace mein har `DecorKit` ek `User` (`SELLER`) ko belong karti hai (`seller_id` Foreign Key → `users(id)`).
- **Production Migration Trap (Backfill Rule):** Agar `decor_kits` table mein pehle se rows hain aur aap seedha `ALTER TABLE decor_kits ADD COLUMN seller_id BIGINT NOT NULL` chalayein, toh PostgreSQL crash kar dega (`contains null values`)!
- **Safe Migration Pattern:**
  1. `users` table banao aur ek default/seed seller insert karo.
  2. `seller_id` ko pehle nullable add karo, existing rows ko seed seller ID se `UPDATE` (backfill) karo, phir `ALTER TABLE decor_kits ALTER COLUMN seller_id SET NOT NULL;` + `FOREIGN KEY (seller_id) REFERENCES users(id)` + `CREATE INDEX` lagao!
- **PostgreSQL Bonus Power (Transactional DDL):** Agar `V3` migration ke beech mein koi syntax error aaye, toh PostgreSQL poora DDL transaction rollback kar deta hai — aadhi-adhoori tables DB mein nahi bachti!

### 14.2 `@ManyToOne(fetch = FetchType.LAZY)` — Sabse Important JPA Rule!
- **Default Trap:** JPA mein `@ManyToOne` by default **`FetchType.EAGER`** hota hai — matlab har kit query par `users` table bhi automatically load hoti hai chahe zaroorat ho ya na ho!
- **Industry Rule:** Hamesha **`@ManyToOne(fetch = FetchType.LAZY)`** lagao (`@OneToMany` pehle se `LAZY` hota hai). Jab seller ka naam chahiye ho tabhi load karo.
- **N+1 Query Problem Kya Hai?**
  - Agar 10 kits load karke loop mein `kit.getSeller().getName()` call karoge (with `LAZY`), toh **1 query (10 kits)** + **10 alag queries (10 sellers)** = **11 SQL queries** chalengi!
  - **Fix:** Repository mein **`@EntityGraph(attributePaths = "seller")`** ya JPQL **`JOIN FETCH`** use karke 1 hi SQL `JOIN` mein sab load kar lena!

### 14.3 Flyway Golden Rule: Applied Migration Kabhi Edit Mat Karo! (Checksum Trap)
- **Rule:** Ek baar koi migration file (`V3__...`) DB par apply ho jaaye, toh use **dubara edit mat karo**!
- **Kyon?** Flyway `flyway_schema_history` table mein har applied file ka **checksum** store karta hai. File edit karne par next startup mein app crash ho jayegi: *"Migration checksum mismatch"*.
- **Solution:** Naye changes (`NOT NULL` constraints ya missing index) ke liye hamesha ek **nayi versioned file (`V4__...`)** banayein.

### 14.4 Spring Data Derived Query Methods (`UserRepository`)
- **Kya hai:** `UserRepository` mein sirf method ka naam likhne (`Optional<User> findByEmailIgnoreCase(String email);` / `boolean existsByEmailIgnoreCase(String email);`) se Spring Data JPA **bina SQL likhe** khud query generate kar deta hai (`SELECT * FROM users WHERE LOWER(email) = LOWER(?)`).
- **Return Type Rule (`existsBy...`):** `findBy...` `Optional<T>` / `List<T>` return karta hai, lekin **`existsBy...` hamesha `boolean` return karta hai** (`Optional` nahi!).
- **PostgreSQL Reserved Keyword Trap (`@Table(name = "users")`):** SQL/PostgreSQL mein `user` ek reserved keyword hai (current DB user ke liye) — isliye table aur `@Table(name = ...)` hamesha plural **`users`** rakhte hain!
- **Email Case-Sensitivity Trap:** Signup/Login mein `"Aarush@gmail.com"` aur `"aarush@gmail.com"` same user hai — isliye hamesha **`IgnoreCase`** (aur `.trim().toLowerCase()` before saving) use karte hain!

### 14.5 Hibernate `ddl-auto=validate` Ek-Tarfa Check Kyon Karta Hai? (Zero-Downtime Rule!)
- **Sawaal:** Agar DB table (`decor_kits`) mein `seller_id` column hai par Java `@Entity` mein nahi hai, toh `ddl-auto=validate` fail kyon nahi hota?
- **Answer (One-Way Validation):** Hibernate sirf **Entity → DB** check karta hai (*"Entity ki har field ke liye DB mein column hai ya nahi?"*). DB mein extra columns ya extra tables (`users`) hone par startup **fail nahi hota**.
- **Production Reason (Rolling Deployments):** Zero-downtime deploy mein pehle DB migration (`V3`) chalti hai jabki purana app code abhi bhi chal raha hota hai. Agar extra DB columns par app crash hoti toh rolling upgrades kabhi nahi ho paate!
- *(Catch: Startup pass ho jayega, par agar DB column `NOT NULL` hai aur Entity mein map nahi hai, toh runtime par `INSERT` PostgreSQL `not-null constraint` se fail hoga — isliye Step 13B/13C mein Entity ko sync karna zaroori hai!)*

---

## 15. Step 13C — Seller Linking & N+1 Query Problem Fix (`@EntityGraph`)

### 15.1 N+1 Query Problem Kya Hai? (Interview #1 JPA Question!)
- Jab `DecorKit` par `@ManyToOne(fetch = FetchType.LAZY)` laga ho aur `toResponse(kit)` mein aap `kit.getSeller().getName()` call karein:
  - **Bina fix ke:** Pehle `1` query 10 kits laati hai (`SELECT * FROM decor_kits LIMIT 10`), phir har kit ke seller ka naam laane ke liye up to `N` alag `SELECT * FROM users WHERE id = ?` queries chalti hain (**Total = 1 + N queries!**).
  - *(Note: `kit.getSeller().getId()` extra query nahi chalata kyunki `seller_id` pehle se `decor_kits` row mein Hibernate proxy ke paas hota hai — query `getName()` par trigger hoti hai!)*

### 15.2 Solution: `@EntityGraph(attributePaths = "seller")`
- **Kya karta hai:** `DecorKitRepository` mein `findAll(Specification<DecorKit> spec, Pageable pageable)` aur `findById(Long id)` override karke `@EntityGraph(attributePaths = "seller")` lagane se Hibernate ek hi SQL query mein **`LEFT JOIN users`** karke kit + seller dono ek sath laata hai (`1` query instead of `1 + N`)!
- **Pagination Safe Rule (Interview Gold!):** `@ManyToOne` (to-one) par `@EntityGraph` + `Pageable` 100% SQL `LIMIT/OFFSET` ke sath chalta hai. (Lekin `@OneToMany` collection par `JOIN FETCH` + `Pageable` memory warning `HHH90003004` deta hai!)
