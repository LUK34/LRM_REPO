# lrmApiSecurity — destination package (Spring Boot 4.1.3, Java 25)

Lets another REST application (for example LRM_BDS) read from the LRM_ITEHS security source. It gets a JWT from LRM_ITEHS and calls its endpoints:

1. **Primary route:** through the API gateway.
2. **Fallback route:** directly to the LRM_ITEHS servers listed in the properties, in priority order.

This is the Boot 4 / Java 25 rewrite of `medasApiSecurity` (Boot 2.7, Java 8).

## Install in a destination project

1. Copy the `lrmApiSecurity` folder to `src/main/java/kw/kng/security/lrmApiSecurity`.
2. Add `kw.kng.security` to the main class scan, next to the project's own package:
   ```java
   @SpringBootApplication(scanBasePackages = {"kw.kng.bds", "kw.kng.security", "kw.kng.prerequisites"})
   ```
3. Copy the settings from `DESTI properties added.txt` into `application.properties`. Then change `app.name`, the gateway URL and route, and the server list. Supply the password through the `LRM_API_PASSWORD` environment variable.
4. Register the client on LRM_ITEHS. Hash the raw password with `kw.kng.itehs.security.apiclient.BCryptPasswordTool hash "<raw password>"`, then add:
   ```properties
   itehs.security.api.clients.bds.app-name=bds
   itehs.security.api.clients.bds.username=bds
   itehs.security.api.clients.bds.password-hash=<BCrypt hash>
   itehs.security.api.clients.bds.enabled=true
   ```

**Dependencies:** only `spring-boot-starter-webmvc` (or `spring-boot-starter-web`). No Lombok, no jjwt and no RestTemplate builder are needed. If the project also has `spring-boot-starter-restclient`, the package uses Boot's preconfigured `RestClient.Builder` automatically.

## Use

```java
@Service
public class ItehsLookupService {
    private final LrmApiClient lrm;
    public ItehsLookupService(LrmApiClient lrm) { this.lrm = lrm; }

    public Map<String, Object> accessOf(long userId) {
        return lrm.get("/itehs_user_access_rest/user/" + userId, new ParameterizedTypeReference<>() {});
    }
}
```

- **GET:** goes through the gateway first. If the gateway is down (no connection, or 502/503/504), each direct server is tried in turn. The server that worked is remembered and tried first next time.
- **POST / PUT / DELETE:** sent once and never replayed on another route, so no duplicate writes. LRM_ITEHS client tokens are **read-only**, so its write endpoints answer 403.
- **401 response:** the cached token is dropped and the call is retried once with a new token. Tokens are renewed one minute before they expire.

### Errors your code may receive

| Exception | When |
|---|---|
| `HttpClientErrorException` (for example `.Unauthorized`, `.Forbidden`, `.NotFound`) | LRM_ITEHS refused the request (4xx) |
| `HttpServerErrorException` | LRM_ITEHS failed (5xx other than 502/503/504) |
| `IllegalStateException` | No route was available, or a write's route failed part-way (not replayed) |

## What changed from medasApiSecurity

| Area | medasApiSecurity (Boot 2.7 / Java 8) | lrmApiSecurity (Boot 4.1.3 / Java 25) |
|---|---|---|
| HTTP client | `RestTemplate` from `org.springframework.boot.web.client.RestTemplateBuilder` with `setConnectTimeout` / `setReadTimeout` | `RestClient` (Spring 7) on the JDK `HttpClient`. In Boot 4, `RestTemplateBuilder` moved to an optional module and its setters were renamed, so the old config no longer compiles. |
| Status checks | `ex.getStatusCode() == HttpStatus.BAD_GATEWAY` | Numeric comparison (`value() == 502`). Since Spring 6, `getStatusCode()` returns `HttpStatusCode`, so comparing with `==` is unreliable. |
| DTOs and properties | Lombok `@Data` (printed the password in `toString`) | Records and plain getters and setters; `toString` never prints the password or token. |
| Token cache | Three separate volatile fields | One immutable record swapped in a single step: no half-updated token. |
| Gateway path | Gateway and direct servers shared the `war` prefix | New `gateway.route` for the gateway prefix (for example `itehs`). `war` is only the direct-server context path. Empty `route` keeps the old behaviour. |
| Generic responses | `Class<T>` only | Also `ParameterizedTypeReference<T>` (for example `List<Dto>`). |
| Code size | Each HTTP method copied the gateway / failover / retry logic | One read path and one write path. |
| Properties | `kng.medas.api.*` | `kng.lrm.api.*`, same structure. `auth-url` defaults to `/api/auth/token`. |

## Verified

- Compiled with `javac --release 25 -Xlint:all` against the Spring Boot 4.1.3 classpath (Spring Framework 7.0.11): no errors and no warnings.
- Tested end to end against a running LRM_ITEHS. 13 of 13 checks passed:
  - gateway down and first server down → falls back to the next server;
  - the working server is remembered and tried first;
  - generic response types work;
  - a write through a dead gateway is not replayed;
  - a client token on a write → 403 (read-only);
  - a call through the gateway route alone works;
  - `gateway.route` and `war` build the right URLs;
  - a wrong password → 401;
  - every route down → `IllegalStateException`;
  - the properties bind correctly and the password never appears in `toString`.
- The 401 drop-token-and-retry-once path was **not** tested end to end.
