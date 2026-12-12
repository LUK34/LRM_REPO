# Java 25 Backend — LRM-ITEHS-4xx-REST-v1

## 1. Agent mandate and precedence
Act as a senior full-stack developer responsible for the independently deployable backend. Read this entire guide and REACT_Front_README.md before editing. The developer defines entities and relationships; do not invent schema or business rules. The modern instructions in this first part override every legacy instruction in the reference appendix. The appendix preserves the complete original guide for traceability, not executable Java 25 code. Inspect the actual target POM and source before generating anything. Plan files, DTO contracts, relationships, authorization, tests and migration impact; implement one vertical slice at a time. Do not change unrelated code. Ask before schema, authentication, deletion or dependency changes.

## 2. Technology and build contract
- Java 25, Spring Boot 4.1.3, Maven wrapper, Spring MVC REST, Spring Security, Spring Data JPA, Hibernate, Spring JDBC, Bean Validation, Lombok and ModelMapper. Use Jakarta persistence/validation/servlet imports. Java SE javax.sql remains valid. Use Java 25 language features where helpful, not preview features by default. Prefer explicit DTO classes for compatibility with existing mapper conventions.
- Use Boot parent 4.1.3 and java.version=25. Boot manages Spring Framework, Security, Hibernate and Jackson; do not independently pin their versions. Boot 4 uses Jackson 3 by default; review custom Jackson integrations rather than mechanically renaming every import. Use spring-boot-starter-webmvc, data-jpa, jdbc, validation, security, actuator and appropriate Boot 4 test starters. Use spring-boot-maven-plugin. Default proposed packaging is executable JAR; if WAR is required, verify Tomcat 11 and provided runtime configuration. No Thymeleaf in REST service.
- Retain ModelMapper, but do not copy 2.4.4 blindly: select a released version verified with Java 25 and test bytecode/proxy mapping. Likewise verify Lombok annotation processing explicitly on JDK 25. No MapStruct substitution without approval.
- Database not specified for new project: Oracle 19c is the legacy reference, PostgreSQL is an alternative only with approval. Choose driver compatible with JDK 25 and actual database; preserve sequences, schema, constraints and multilingual text. Do not automatically migrate Oracle SQL to PostgreSQL. Use environment variables for credentials, ddl-auto=validate on existing schemas, approved migrations only. Never use production data in tests.
- Swagger: use org.springdoc:springdoc-openapi-starter-webmvc-ui 3.2.1 (published compatibility matrix lists 3.1.x–3.2.x for Boot 4.1). Keep io.swagger.v3.oas.annotations. Verify dependency resolution and /v3/api-docs. Do not reuse springdoc 1.5.9.
- Legacy JESPA, JJWT, Caffeine, ClassGraph, WebJars, Oracle NLS and Eureka dependencies are inventoried in appendix. Add only those actually required and verified. Prefer Spring Security OAuth2 resource server for bearer JWT verification when an issuer is agreed; no homegrown token validation. Cache is optional.

Official verification references: https://github.com/springdoc/springdoc.github.io/blob/master/src/docs/asciidoc/faq.adoc ; https://spring.io/projects/spring-boot ; https://spring.io/projects/spring-cloud ; https://start.spring.io/ . Before generation resolve exact dependencies with Maven and check Spring Cloud supported versions for Boot 4.1.3; do not copy Cloud 2021.0.9 or guess a train. Run java -version, mvnw.cmd -v, mvnw.cmd dependency:tree, mvnw.cmd clean verify. Record resolved versions. This guide is not a tested POM.

## 3. Mandatory package structure
```text
src/main/java/kw/kng/itehs/
  LrmItehsApplication.java
  entity/
  dto/
  rest/
  service/                 # interfaces and implementations
  repo/jpa/
  repo/jdbc/
  mapper/LrmMapperService.java
  mapper/LrmMapperServiceImpl.java
  config/                  # proposed
  security/                # proposed
  exception/               # proposed
src/main/resources/application.yml
src/test/java/kw/kng/itehs/
```
Conceptual generation: Entity → Repo → Service interface/implementation → DTO → REST. Actual compilation order: inspect entity, design DTO, repository, mapper, service, controller, tests. Runtime: REST DTO → service authorization and validation → resolve references → mapper → repository → database → mapper → DTO → response. No entities in JSON.

## 4. Relationship and mapping rules
Preserve all 16 entity inventories and relationship details in appendix. Master: scalar mapping. Child: resolve parent from repository and pass managed entity into mapper. Association: resolve both endpoints, enforce uniqueness, retain explicit association entity and status rather than replacing with ManyToMany. SubOptionSetup has alternative parents: inspect original parent-type rules and require exactly the appropriate parent; clear the other on reassignment. Preserve owning ManyToOne join columns, inverse mappedBy Java property, lazy fetching, constraints and sequence allocation. Review cascade ALL/orphanRemoval individually because hard deletion may cascade. Maintain both sides when modifying collections. Avoid Lombok @Data on entities with associations; use controlled equals/hashCode and exclude relationships from toString. Never serialize password hashes or sensitive user data.

Central mapper contract: rename MapperService to LrmMapperService and MapperServiceImpl to LrmMapperServiceImpl, move to mapper package. Keep per-entity create, update and response methods; inject ModelMapper as a bean, configure explicit TypeMaps and skip identifiers, audit, collections and relationship fields on inbound mappings. Map outbound foreign-key IDs explicitly. Do not query repositories in mapper. Use managed entity update, not replacement. For PUT validate required fields and define null-clearing behavior; for PATCH distinguish absent from explicit null. Never globally skip null without defining semantics. Map inside transaction or use projection/fetch plan. Test each direction and every writable field, particularly orderNo and displayStatus omitted by legacy AppSetup update.

```java
public interface LrmMapperService {
    AppSetupDto toAppSetupDto(AppSetup entity);
    AppSetup toAppSetupEntity(AppSetupDto dto);
    void updateAppSetupEntity(AppSetupDto dto, AppSetup target);
    SubModuleSetup toSubModuleSetupEntity(SubModuleSetupDto dto, ModuleSetup parent);
    AppModule toAppModuleEntity(AppModuleDto dto, AppSetup app, ModuleSetup module);
}
```
Illustrative signatures only; complete all methods from appendix and actual entities. For child update explicitly set parent after scalar mapping; association update checks uniqueness excluding current row. Audit fields set by service from authenticated principal and server clock. Do not trust client createdBy/updatedBy/deletedBy. Preserve legacy Y/N status semantics separately from deletedStatus and displayStatus.

## 5. Repository, service and API contract
JPA repositories extend JpaRepository with actual ID type. Keep derived queries and explicit JPQL from appendix after checking Hibernate compatibility. Use bound parameters for JDBC via NamedParameterJdbcTemplate, explicit RowMapper, null handling and safe allowlisted sort. JDBC is for read models/joins where useful; never concatenate input into SQL. Test native SQL against actual dialect. Use read-only transactions for reads, write transactions for mutations; map lazy relations before leaving transaction. Avoid N+1 with projections or targeted fetch plans. Set open-in-view=false. Enforce unique constraints in database as well as service prechecks; map conflicts to 409. Consider optimistic locking only with schema approval.

Keep existing endpoint names as compatibility baseline; proposed common gateway prefix /itehs, stripped once by gateway. AppSetup example:

| Method | Service path | Result |
|---|---|---|
| GET | /itehs_app_setup_rest/page?keyword=&status=&page=0&size=10 | stable page DTO |
| GET | /itehs_app_setup_rest/details/{appId} | DTO or 404 |
| POST | /itehs_app_setup_rest/create | 201 + DTO |
| PUT | /itehs_app_setup_rest/update/{appId} | 200 + DTO |
| DELETE | /itehs_app_setup_rest/delete_soft/{appId} | 204 |
| DELETE | /itehs_app_setup_rest/delete/{appId} | 204, restricted |

These are proposed modern response conventions; reconcile existing clients before changing legacy responses. Use path ID as authority; reject conflicting body ID. Soft deletion sets deletedStatus, deletedBy and timestamp, excludes deleted rows from normal reads; hard deletion requires explicit permission and FK review. All/active/inactive/search endpoints only where actual module requires them. Page response must be stable rather than serializing Hibernate entities or relying on internal PageImpl JSON:
```java
public record PageResponse<T>(java.util.List<T> content, int number, int size,
    long totalElements, int totalPages) {
    public static <T> PageResponse<T> from(org.springframework.data.domain.Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
            page.getTotalElements(), page.getTotalPages());
    }
}
```
Zero-based pages, default size 10, max proposed 100, stable ordering with ID tie-breaker, combine keyword/status/deleted filters before pagination. Preserve DTO fields from appendix; separate write/read DTOs for UserSetup so password is write-only and hash never returned. Validate lengths, required fields, IDs, status values, parent existence and authorization. Use @RestControllerAdvice with ProblemDetail for 400/401/403/404/409/500, field errors without sensitive data. Configure security entry point/access denied handler separately. No stack traces to clients.

## 6. Swagger and security
Follow BmeCampRest reference: @Tag at class, @Operation on every method, @ApiResponse for actual success and failure codes, @Parameter for filters/path, @Schema for DTO fields. @Valid @RequestBody for writes. Document pagination, examples, bearer security scheme if selected, and 400/401/403/404/409. Verify generated JSON and Swagger UI at /swagger-ui/index.html. Protect docs outside development. Use constructor injection and SecurityFilterChain lambda configuration, method-level RBAC and object-level checks; deny by default. PasswordEncoder for passwords; no plaintext, no tokens in logs. CORS only approved frontend origin; gateway and service must not duplicate headers. CSRF stays enabled for cookie/session auth; only disable for explicitly stateless bearer-only API after review. Gateway is not the sole security boundary. Agree identity issuer, roles, token lifetime and refresh before coding authentication.

## 7. Microservice rollout
Phase 1: standalone REST on proposed localhost:9090, discovery disabled in standalone profile; test Swagger, database, RBAC and all CRUD first. Phase 2: reuse existing Eureka (proposed 8761) and gateway (8888); register spring.application.name=lrm-itehs-4xx-rest-v1, enable discovery in integration profile. Gateway route Path=/itehs/**, StripPrefix=1, uri=lb://lrm-itehs-4xx-rest-v1. Verify exact gateway configuration namespace for installed Cloud release and existing route conventions; proposed route must be approved. Frontend uses http://localhost:8888/itehs only, not direct service port. Eureka is discovery, not a browser endpoint. Start Eureka → gateway → service → frontend; check registration, health, gateway path, authorization and JSON. Add second instance only after single instance passes; verify load balancing and failure behavior. No automatic retry of non-idempotent writes.
Phase 3 (future, not mandatory now): centralized config/secrets, Micrometer tracing/metrics, resilience/timeouts/circuit breakers, Redis cache, Kafka/outbox/idempotent consumers, service-owned data, containers/Kubernetes and CI/CD as justified. Do not split entities across services prematurely or add infrastructure without approval.

## 8. Acceptance gate
Test mapper scalar/child/association, validation, duplicate and missing parent, alternate parent, update coverage, soft/hard delete, Arabic/English, search/status pagination, JDBC and SQL dialect, security and Swagger. Use isolated test DB, MockMvc and integration tests; verify gateway separately. Report changed files, actual commands/results, unresolved dependencies, schema decisions and security risks. No claim of successful build until run. Keep API contract synchronized with frontend guide.

## Appendix — complete legacy source guide (historical evidence only)
Everything below is preserved verbatim, including old packages, imports, versions, snippets and instructions. Do not execute or copy it unmodified. Some excerpts are incomplete or duplicated; inspect original source before using. Modern rules above override all conflicts.

# Java 8 Backend Development Guide — KNG

## 1. Agent contract
Read this guide before generating code. The developer defines entities and relationships; treat those definitions as authoritative. Inspect the target POM and existing security, schema and naming conventions before editing. Do not invent columns, endpoints, parent IDs or dependencies. Present a file-level plan, then implement and test a small vertical slice. Preserve existing code outside the requested scope. Ask before changing schema, authentication or deletion policy.

Reference root: `D:\LRM AI\template to refer\KNG-ITEHS`. Swagger reference: `D:\LRM AI\template to refer\Swagger applied in Rest Example\BmeCampRest.java`. These are local paths for the coding agent, not paths accessible in this analysis.

## 2. Verified build contract
Spring Boot 2.7.6, Java 1.8, WAR named `itehs`, Spring Cloud 2021.0.9. Use `javax.persistence` and `javax.validation`, not Jakarta. No records, text blocks, var, List.of or Stream.toList. Use Java 8 streams and Collectors.toList. Do not migrate to Boot 3/4. The following dependency inventory comes from the uploaded POM (commented dependencies excluded).

| Dependency | Version | Scope |
|---|---|---|
| `org.springframework.boot:spring-boot-starter-data-jpa` | Managed | compile |
| `org.springframework.cloud:spring-cloud-starter-netflix-eureka-client` | Managed | compile |
| `org.springframework.boot:spring-boot-starter-web` | Managed | compile |
| `org.springframework.boot:spring-boot-starter-cache` | Managed | compile |
| `org.springframework.boot:spring-boot-starter-validation` | Managed | compile |
| `com.github.ben-manes.caffeine:caffeine` | 2.9.3 | compile |
| `org.springframework.boot:spring-boot-devtools` | Managed | runtime |
| `org.springframework.boot:spring-boot-starter-test` | Managed | test |
| `jespa:jespa` | 1.2.5 | compile |
| `org.springframework.boot:spring-boot-starter-security` | Managed | compile |
| `org.springframework.security:spring-security-test` | Managed | test |
| `io.jsonwebtoken:jjwt-api` | 0.11.5 | compile |
| `io.jsonwebtoken:jjwt-impl` | 0.11.5 | runtime |
| `io.jsonwebtoken:jjwt-jackson` | 0.11.5 | runtime |
| `com.oracle.database.jdbc:ojdbc8` | 23.26.1.0.0 | compile |
| `com.oracle.database.nls:orai18n` | 23.26.1.0.0 | compile |
| `org.springframework.boot:spring-boot-starter-actuator` | Managed | compile |
| `org.springdoc:springdoc-openapi-ui` | 1.5.9 | compile |
| `io.github.classgraph:classgraph` | 4.8.165 | compile |
| `org.webjars:webjars-locator-core` | 0.58 | compile |
| `org.springframework.boot:spring-boot-starter-thymeleaf` | Managed | compile |
| `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect` | Managed | compile |
| `org.projectlombok:lombok` | Managed | compile |
| `org.modelmapper:modelmapper` | 2.4.4 | compile |

JPA handles entity persistence; Spring MVC exposes JSON; validation checks DTOs; ModelMapper 2.4.4 handles scalar mapping; Oracle JDBC and orai18n support database access; Thymeleaf renders pages. Eureka, JWT, JESPA and Spring Security are existing infrastructure, not permission to redesign authentication. Caffeine/cache and Actuator are available. Verify local JESPA artifact availability and Java 8 compatibility of resolved dependencies. Do not assume that a declared dependency has been runtime-tested.

## 3. Package layout and generation order
Base package `kw.kng.eclinic`: `entity/core`, `dto/core`, `repo/jpa/core`, `repo/jdbc`, `service/core`, `rest/core`. The actual JPA core repositories are one level deeper than the requested path. Generate entity review → DTO contract → repository → MapperService interface and implementation → domain service interface and implementation → REST controller → tests. DTOs must be designed before services compile, even if the conceptual flow is Entity → Repo → Service → DTO → REST.

Runtime request: REST receives DTO → service validates and resolves references using repos → mapper creates or updates entity → repo saves → mapper returns DTO → REST returns JSON. Reads reverse the flow. Do not expose entities directly.

## 4. Entity relationships
A master owns its scalar business data. A child has a foreign key to a parent. A mapping entity represents a relationship as a separate row with its own ID and status; do not replace it with direct ManyToMany. ManyToOne is the owning side containing the join column. OneToMany with mappedBy is inverse; mappedBy names the Java property, not the database column. LAZY means related data is fetched when accessed; map inside a transaction when required. Cascade and orphanRemoval must be reviewed per relationship, not copied globally. Maintain both sides of bidirectional relationships when manipulating collections. Oracle sequence names, allocation sizes, schema, nullable constraints and uniqueness must match the target database.

### Verified entity inventory
The following excerpts preserve actual relationship annotations and fields. Review the full files for constraints, audit fields and lifecycle behavior.

### AppModule

```java
@Table(name = "KNG_APP_MODULE",
schema = "ECLINIC",
uniqueConstraints =
{
@UniqueConstraint(columnNames = {"APP_ID", "MODULE_ID"})

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_app_module_seq_gen")
@SequenceGenerator(
name = "kng_app_module_seq_gen",
sequenceName = "KNG_APP_MODULE_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@SequenceGenerator(
name = "kng_app_module_seq_gen",
sequenceName = "KNG_APP_MODULE_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="APP_ID", referencedColumnName = "APP_ID", nullable = false)
private AppSetup appToModule;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="MODULE_ID", referencedColumnName = "MODULE_ID", nullable = false)
private ModuleSetup moduleToApp;
```
DTO fields: Long id, Long appId, Long moduleId, String status.

### AppReport

```java
@Table(name = "KNG_APP_REPORT",
schema = "ECLINIC",
uniqueConstraints =
{
@UniqueConstraint(columnNames = {"APP_ID", "REPORT_ID"})

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_app_report_seq_gen")
@SequenceGenerator(
name = "kng_app_report_seq_gen",
sequenceName = "KNG_APP_REPORT_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@SequenceGenerator(
name = "kng_app_report_seq_gen",
sequenceName = "KNG_APP_REPORT_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="APP_ID", referencedColumnName = "APP_ID", nullable = false)
private AppSetup appToReport;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="REPORT_ID", referencedColumnName = "REPORT_ID", nullable = false)
private ReportSetup reportToApp;
```
DTO fields: Long id, Long appId, Long reportId, String status.

### AppSetup

```java
@Table(name = "KNG_APP_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_app_setup_seq_gen")
@SequenceGenerator(
name = "kng_app_setup_seq_gen",
sequenceName = "KNG_APP_SETUP_SEQ",
allocationSize = 1
)
@Column(name="APP_ID")
private Long appId;

@SequenceGenerator(
name = "kng_app_setup_seq_gen",
sequenceName = "KNG_APP_SETUP_SEQ",
allocationSize = 1
)
@Column(name="APP_ID")
private Long appId;

@OneToMany(mappedBy = "appToModule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private Set<AppModule> appToModule = new HashSet<>();

@OneToMany(mappedBy = "appToReport", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private Set<AppReport> appToReport = new HashSet<>();

@OneToMany(mappedBy = "appToTemplate", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private Set<AppTemplate> appToTemplate = new HashSet<>();

* Previous implementation using @ManyToMany.
*
* Retained only as reference during the RBAC redesign.
*
* DO NOT USE.
*
* =========================================================================
*/

/*
@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
name = "KNG_APP_MODULE",
joinColumns = @JoinColumn(name = "APP_ID"),
inverseJoinColumns = @JoinColumn(name = "MODULE_ID")
)
private Set<KngModuleSetup> modules = new HashSet<>();

@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
name = "KNG_APP_MODULE",
joinColumns = @JoinColumn(name = "APP_ID"),
inverseJoinColumns = @JoinColumn(name = "MODULE_ID")
)
private Set<KngModuleSetup> modules = new HashSet<>();
```
DTO fields: Long appId, String appName, String appTitleEn, String appTitleAr, String appDescription, String status, String colorCode, String appCode, String emojiCode, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### AppTemplate

```java
@Table(name = "KNG_APP_TEMPLATE",
schema = "ECLINIC",
uniqueConstraints =
{
@UniqueConstraint(columnNames = {"APP_ID", "TEMPLATE_ID"})

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_app_template_seq_gen")
@SequenceGenerator(
name = "kng_app_template_seq_gen",
sequenceName = "KNG_APP_TEMPLATE_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@SequenceGenerator(
name = "kng_app_template_seq_gen",
sequenceName = "KNG_APP_TEMPLATE_SEQ",
allocationSize = 1
)
@Column(name = "ID")
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="APP_ID", referencedColumnName = "APP_ID", nullable = false)
private AppSetup appToTemplate;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="TEMPLATE_ID", referencedColumnName = "TEMPLATE_ID", nullable = false)
private TemplateSetup templateToApp;
```
DTO fields: Long id, Long appId, Long templateId, String status.

### ModuleSetup

```java
@Table(name="KNG_MODULE_SETUP", schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_module_setup_seq_gen")
@SequenceGenerator(
name = "kng_module_setup_seq_gen",
sequenceName = "KNG_MODULE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="MODULE_ID")
private Long moduleId;

@SequenceGenerator(
name = "kng_module_setup_seq_gen",
sequenceName = "KNG_MODULE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="MODULE_ID")
private Long moduleId;

@OneToMany(mappedBy = "moduleSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private List<SubModuleSetup> subModuleSetup = new ArrayList<>();

@OneToMany(mappedBy = "moduleToApp", fetch = FetchType.LAZY)
private Set<AppModule> moduleToApp = new HashSet<>();

@OneToMany(mappedBy="moduleSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private List<SubOptionSetup> subOptionSetup = new ArrayList<>();

@OneToMany( mappedBy="moduleToPrivilege",  fetch = FetchType.LAZY)
private Set<PrivilegeModule> moduleToPrivilege = new HashSet<>();
```
DTO fields: Long moduleId, String moduleNameEn, String moduleNameAr, String moduleCode, String fontIcon, String urlLink, String status, String subModuleStatus, String emojiCode, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### PrivilegeModule

```java
@Table(name="KNG_PRIVILEGE_MODULE",
schema = "ECLINIC",
uniqueConstraints =
{
@UniqueConstraint(
columnNames =
{
"PRIVILEGE_ID",
"MODULE_ID"
})

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_privilege_module_seq_gen")
@SequenceGenerator(
name = "kng_privilege_module_seq_gen",
sequenceName = "KNG_PRIVILEGE_MODULE_SEQ",
allocationSize = 1
)
@Column(name="ID")
private Long id;

@SequenceGenerator(
name = "kng_privilege_module_seq_gen",
sequenceName = "KNG_PRIVILEGE_MODULE_SEQ",
allocationSize = 1
)
@Column(name="ID")
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(
name = "PRIVILEGE_ID",
referencedColumnName = "PRIVILEGE_ID",
nullable = false)
private PrivilegeSetup privilegeToModule;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(
name = "MODULE_ID",
referencedColumnName = "MODULE_ID",
nullable = false)
private ModuleSetup moduleToPrivilege;
```
DTO fields: Long id, Long privilegeId, Long moduleId, String status.

### PrivilegeSetup

```java
@Table(name = "KNG_PRIVILEGE_SETUP", schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_privilege_setup_seq_gen")
@SequenceGenerator(name = "kng_privilege_setup_seq_gen", sequenceName = "KNG_PRIVILEGE_SETUP_SEQ", allocationSize = 1)
@Column(name = "PRIVILEGE_ID")
private Long privilegeId;

@SequenceGenerator(name = "kng_privilege_setup_seq_gen", sequenceName = "KNG_PRIVILEGE_SETUP_SEQ", allocationSize = 1)
@Column(name = "PRIVILEGE_ID")
private Long privilegeId;

@OneToMany(mappedBy = "privilegeToUser", fetch = FetchType.LAZY)
private Set<UserPrivilege> privilegeToUser = new HashSet<>();

@OneToMany(mappedBy = "privilegeToModule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private Set<PrivilegeModule> privilegeToModule = new HashSet<>();
```
DTO fields: Long privilegeId, String privilegeNameEn, String privilegeNameAr, String privilegeCode, String status, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### ReportSetup

```java
@Table(name="KNG_REPORT_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_report_setup_seq_gen")
@SequenceGenerator(
name = "kng_report_setup_seq_gen",
sequenceName = "KNG_REPORT_SETUP_SEQ",
allocationSize = 1
)
@Column(name="REPORT_ID")
private Long reportId;

@SequenceGenerator(
name = "kng_report_setup_seq_gen",
sequenceName = "KNG_REPORT_SETUP_SEQ",
allocationSize = 1
)
@Column(name="REPORT_ID")
private Long reportId;

@OneToMany(mappedBy = "reportSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private List<SubReportSetup> subReportSetup = new ArrayList<>();

@OneToMany(mappedBy = "reportToApp", fetch = FetchType.LAZY)
private Set<AppReport> reportToApp = new HashSet<>();
```
DTO fields: Long reportId, String reportNameEn, String reportNameAr, String status, String subReportStatus, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### SubModuleSetup

```java
@Table(name="KNG_SUB_MODULE_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_sub_module_setup_seq_gen")
@SequenceGenerator(
name = "kng_sub_module_setup_seq_gen",
sequenceName = "KNG_SUB_MODULE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_MODULE_ID")
private Long subModuleId;

@SequenceGenerator(
name = "kng_sub_module_setup_seq_gen",
sequenceName = "KNG_SUB_MODULE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_MODULE_ID")
private Long subModuleId;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="MODULE_ID", referencedColumnName = "MODULE_ID", nullable = false)
private ModuleSetup moduleSetup;

@OneToMany(mappedBy = "subModuleSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private List<SubOptionSetup> subOptionSetup = new ArrayList<>();
```
DTO fields: Long subModuleId, String subModuleNameEn, String subModuleNameAr, String subModuleCode, String fontIcon, String urlLink, String status, Long moduleId, String emojiCode, String subOptionStatus, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### SubOptionSetup

```java
@Table(name="KNG_SUB_OPTION_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_sub_option_setup_seq_gen")
@SequenceGenerator(
name = "kng_sub_option_setup_seq_gen",
sequenceName = "KNG_SUB_OPTION_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_OPTION_ID")
private Long subOptionId;

@SequenceGenerator(
name = "kng_sub_option_setup_seq_gen",
sequenceName = "KNG_SUB_OPTION_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_OPTION_ID")
private Long subOptionId;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="SUB_MODULE_ID", referencedColumnName = "SUB_MODULE_ID", nullable = true)
private SubModuleSetup subModuleSetup;

/* @OneToMany(mappedBy = "subOptionSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private Set<UserSubOption> userSubOption = new HashSet<>();

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name="MODULE_ID", referencedColumnName = "MODULE_ID", nullable = true)
private ModuleSetup moduleSetup;
```
DTO fields: Long subOptionId, String optionNameEn, String optionNameAr, String subOptionCode, String optionLabel, String urlLink, String fontIcon, String optionType, String status, String displayStatus, Long orderNo, String description, Long createdBy, Long updatedBy, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp, Long moduleId, Long subModuleId.

### SubReportSetup

```java
@Table(name="KNG_SUB_REPORT_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_sub_report_setup_seq_gen")
@SequenceGenerator(
name = "kng_sub_report_setup_seq_gen",
sequenceName = "KNG_SUB_REPORT_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_REPORT_ID")
private Long subReportId;

@SequenceGenerator(
name = "kng_sub_report_setup_seq_gen",
sequenceName = "KNG_SUB_REPORT_SETUP_SEQ",
allocationSize = 1
)
@Column(name="SUB_REPORT_ID")
private Long subReportId;

@ManyToOne(fetch = FetchType.LAZY)
//@ManyToOne
@JoinColumn(name="REPORT_ID", referencedColumnName = "REPORT_ID", nullable = false)
private ReportSetup reportSetup;

//@ManyToOne
@JoinColumn(name="REPORT_ID", referencedColumnName = "REPORT_ID", nullable = false)
private ReportSetup reportSetup;
```
DTO fields: Long subReportId, String subReportNameEn, String subReportNameAr, String modalTarget, String buttonClass, String status, Long reportId, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### TemplateConfigSetup

```java
@Table(name="KNG_TEMPLATE_CONFIG_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_template_config_setup_seq_gen")
@SequenceGenerator(
name = "kng_template_config_setup_seq_gen",
sequenceName = "KNG_TEMPLATE_CONFIG_SETUP_SEQ",
allocationSize = 1
)
@Column(name="CONFIG_ID")
private Long configId;

@SequenceGenerator(
name = "kng_template_config_setup_seq_gen",
sequenceName = "KNG_TEMPLATE_CONFIG_SETUP_SEQ",
allocationSize = 1
)
@Column(name="CONFIG_ID")
private Long configId;

@ManyToOne(fetch = FetchType.LAZY)
//@ManyToOne
@JoinColumn(name="TEMPLATE_ID", referencedColumnName = "TEMPLATE_ID", nullable = false)
private TemplateSetup templateSetup;

//@ManyToOne
@JoinColumn(name="TEMPLATE_ID", referencedColumnName = "TEMPLATE_ID", nullable = false)
private TemplateSetup templateSetup;
```
DTO fields: Long configId, String configNameEn, String configNameAr, String status, String templateContentEn, String templateContentAr, Long templateId, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### TemplateSetup

```java
@Table(name="KNG_TEMPLATE_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_template_setup_seq_gen")
@SequenceGenerator(
name = "kng_template_setup_seq_gen",
sequenceName = "KNG_TEMPLATE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="TEMPLATE_ID")
private Long templateId;

@SequenceGenerator(
name = "kng_template_setup_seq_gen",
sequenceName = "KNG_TEMPLATE_SETUP_SEQ",
allocationSize = 1
)
@Column(name="TEMPLATE_ID")
private Long templateId;

@OneToMany(mappedBy = "templateSetup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
private List<TemplateConfigSetup> templateConfigSetup = new ArrayList<>();

@OneToMany(mappedBy = "templateToApp", fetch = FetchType.LAZY)
private Set<AppTemplate> templateToApp = new HashSet<>();
```
DTO fields: Long templateId, String templateNameEn, String templateNameAr, String status, String templateConfigStatus, String templateCode, Long createdBy, Long updatedBy, String displayStatus, Long orderNo, String deletedStatus, Long deletedBy, LocalDateTime deletionDateTimeStamp.

### UserMonitor

```java
@Table(name = "KNG_USR_MNTR",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_usr_mntr_seq_gen")
@SequenceGenerator(
name = "kng_usr_mntr_seq_gen",
sequenceName = "KNG_USR_MNTR_SEQ",
allocationSize = 1
)
@Column(name="AUDIT_ID")
private Long auditId;

@SequenceGenerator(
name = "kng_usr_mntr_seq_gen",
sequenceName = "KNG_USR_MNTR_SEQ",
allocationSize = 1
)
@Column(name="AUDIT_ID")
private Long auditId;
```
DTO fields: Long sysuid, Long militaryId, Long civilId, String actionType, String userNameEn, String userNameAr, String appName, String moduleName, String subModuleName, String subOptionName, String url, String ipAddress, String status, String errorMessage, LocalDateTime createdAt.

### UserSetup

```java
@Table(name="KNG_USER_SETUP",schema = "ECLINIC")

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_user_setup_seq_gen")
@SequenceGenerator(
name = "kng_user_setup_seq_gen",
sequenceName = "KNG_USER_SETUP_SEQ",
allocationSize = 1
)
@Column(name="USER_ID")
private Long userId;

@SequenceGenerator(
name = "kng_user_setup_seq_gen",
sequenceName = "KNG_USER_SETUP_SEQ",
allocationSize = 1
)
@Column(name="USER_ID")
private Long userId;

@OneToMany(
mappedBy = "userToPrivilege",
cascade = CascadeType.ALL,
orphanRemoval = true,
fetch = FetchType.LAZY)
private Set<UserPrivilege> userToPrivilege = new HashSet<>();
```
DTO fields: Long userId, String userLabel, String userNameEn, String userNameAr, String password, Long militaryId, Long civilId, Long sysuid, String userRank, Long unitCode, String unit, LocalDate dob, String gender, String status, LocalDateTime creationDateTimeStamp, Long createdBy, LocalDateTime updationDateTimeStamp, Long updatedBy.

### UserPrivilege

```java
@Table(name="KNG_USER_PRIVILEGE",
schema = "ECLINIC",
uniqueConstraints =
{
@UniqueConstraint(
columnNames =
{
"USER_ID",
"PRIVILEGE_ID"
})

@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kng_user_privilege_seq_gen")
@SequenceGenerator(
name = "kng_user_privilege_seq_gen",
sequenceName = "KNG_USER_PRIVILEGE_SEQ",
allocationSize = 1
)
@Column(name="ID")
private Long id;

@SequenceGenerator(
name = "kng_user_privilege_seq_gen",
sequenceName = "KNG_USER_PRIVILEGE_SEQ",
allocationSize = 1
)
@Column(name="ID")
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(
name = "USER_ID",
referencedColumnName = "USER_ID",
nullable = false)
private UserSetup userToPrivilege;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(
name = "PRIVILEGE_ID",
referencedColumnName = "PRIVILEGE_ID",
nullable = false)
private PrivilegeSetup privilegeToUser;
```
DTO fields: Long id, Long userId, Long privilegeId, String status.

## 5. Centralized mapping
`KngPrivApplication` creates the ModelMapper bean with private field matching enabled and skipNullEnabled(false). Nulls are therefore not ignored. It also registers HiddenHttpMethodFilter, session locale en-US, UTF-8 message bundles and a `lang` locale interceptor.

Use MapperService as the public mapping contract and MapperServiceImpl as the @Service implementation. Inject it into business services. Mapper methods return null for null inputs; services must still reject invalid requests. For masters, ModelMapper creates a DTO or entity; for children, flatten parent IDs on read and explicitly attach the resolved parent on write; for mapping entities, resolve both references. AppModule/AppReport/AppTemplate explicitly construct new mapping entities and set ID, status and both references. UserPrivilege uses ModelMapper then assigns references. SubOptionSetup is a child with two parent references, not automatically a mapping entity. UserSetup DOB converts LocalDateTime to LocalDate on read; the service handles reverse conversion. Update helpers mutate an existing entity rather than replacing it, protecting identity and fields not explicitly changed. The service must resolve IDs using repository lookups and validate cross-parent consistency before mapping. Never create an unmanaged parent with only an ID as a shortcut.

### Actual mapper contract

```java
package kw.kng.eclinic.service.core;

import kw.kng.eclinic.dto.core.AppModuleDto;
import kw.kng.eclinic.dto.core.AppReportDto;
import kw.kng.eclinic.dto.core.AppSetupDto;
import kw.kng.eclinic.dto.core.AppTemplateDto;
import kw.kng.eclinic.dto.core.ModuleSetupDto;
import kw.kng.eclinic.dto.core.OfficeDetailsDto;
import kw.kng.eclinic.dto.core.PrivilegeSetupDto;
import kw.kng.eclinic.dto.core.ReportSetupDto;
import kw.kng.eclinic.dto.core.SubModuleSetupDto;
import kw.kng.eclinic.dto.core.SubOptionSetupDto;
import kw.kng.eclinic.dto.core.SubReportSetupDto;
import kw.kng.eclinic.dto.core.TemplateConfigSetupDto;
import kw.kng.eclinic.dto.core.TemplateSetupDto;
import kw.kng.eclinic.dto.core.UserPrivilegeDto;
import kw.kng.eclinic.dto.core.UserSetupDto;
import kw.kng.eclinic.dto.core.WorkstationDto;
import kw.kng.eclinic.entity.core.AppModule;
import kw.kng.eclinic.entity.core.AppReport;
import kw.kng.eclinic.entity.core.AppSetup;
import kw.kng.eclinic.entity.core.AppTemplate;
import kw.kng.eclinic.entity.core.ModuleSetup;
import kw.kng.eclinic.entity.core.OfficeDetails;
import kw.kng.eclinic.entity.core.PrivilegeSetup;
import kw.kng.eclinic.entity.core.ReportSetup;
import kw.kng.eclinic.entity.core.SubModuleSetup;
import kw.kng.eclinic.entity.core.SubOptionSetup;
import kw.kng.eclinic.entity.core.SubReportSetup;
import kw.kng.eclinic.entity.core.TemplateConfigSetup;
import kw.kng.eclinic.entity.core.TemplateSetup;
import kw.kng.eclinic.entity.core.UserPrivilege;
import kw.kng.eclinic.entity.core.UserSetup;
import kw.kng.eclinic.entity.core.Workstation;

public interface MapperService 
{
	/*
			Master Entity → 	updateXxxEntity(dto, entity)
			Child Entity → 		updateXxxEntity(dto, entity, parent)
			Mapping Entity → 	updateXxxEntity(dto, entity, parent1, parent2)
	*/
	
	
	/* 	################################################################################################################################## */
								// MASTER ENTITY -> PARENT
	/* 	################################################################################################################################## */
							 // APP SETUP (MASTER ENTITY)
	// ENTITY -> DTO  
	AppSetupDto mapToAppSetupDto(AppSetup entity);
	// DTO -> ENTITY 
	AppSetup mapToAppSetupEntity(AppSetupDto dto);

	 							// MODULE_SETUP (MASTER ENTITY)
	// ENTITY -> DTO  
	ModuleSetupDto mapToModuleSetupDto(ModuleSetup entity);
	// DTO -> ENTITY  
	ModuleSetup mapToModuleSetupEntity(ModuleSetupDto dto);

								// REPORT_SETUP (MASTER ENTITY)
	// ENTITY -> DTO  
	ReportSetupDto mapToReportSetupDto(ReportSetup entity);
	// DTO -> ENTITY  
	ReportSetup mapToReportSetupEntity(ReportSetupDto dto);

								//TEMPLATE_SETUP (MASTER ENTITY)
	// ENTITY -> DTO  
	TemplateSetupDto mapToTemplateSetupDto(TemplateSetup entity);
	// DTO -> ENTITY 
	TemplateSetup mapToTemplateSetupEntity(TemplateSetupDto dto);

								//PRIVILEGE_SETUP (MASTER ENTITY)
	//ENTITY -> DTO  
	PrivilegeSetupDto mapToPrivilegeSetupDto(PrivilegeSetup entity);
	// DTO -> ENTITY 
	PrivilegeSetup mapToPrivilegeSetupEntity(PrivilegeSetupDto dto);
						
								//USER_SETUP (MASTER ENTITY)
	//ENTITY -> DTO 
	UserSetupDto mapToUserSetupDto(UserSetup entity);
	// DTO -> ENTITY 
	UserSetup mapToUserSetupEntity(UserSetupDto dto);

								//OFFICE_DETAILS (MASTER ENTITY)
	//ENTITY -> DTO
	OfficeDetailsDto mapToOfficeDetailsDto(OfficeDetails entity);
	//DTO -> ENTITY
	OfficeDetails mapToOfficeDetailsEntity(OfficeDetailsDto dto);
		
	
	/* 	################################################################################################################################## */
							// MASTER ENTITY -> CHILD ( 1 TO MANY )
	/* 	################################################################################################################################## */
						
	
						//SUB_MODULE_SETUP (CHILD ENTITY)
	// ENTITY -> DTO 
	SubModuleSetupDto mapToSubModuleSetupDto(SubModuleSetup entity);

	// DTO -> ENTITY 
	SubModuleSetup mapToSubModuleSetupEntity(SubModuleSetupDto dto, ModuleSetup module);
	
							//SUB_OPTION_SETUP (CHILD ENTITY)
	// ENTITY -> DTO
	SubOptionSetupDto mapToSubOptionSetupDto(SubOptionSetup entity);
	// DTO -> ENTITY
	SubOptionSetup mapToSubOptionSetupEntity(SubOptionSetupDto dto, ModuleSetup module, SubModuleSetup subModule);
	
	
	
							//SUB_REPORT_SETUP  (CHILD ENTITY)
	// ENTITY -> DTO 
	SubReportSetupDto mapToSubReportSetupDto(SubReportSetup entity);

	// DTO -> ENTITY 
	SubReportSetup mapToSubReportSetupEntity(SubReportSetupDto dto, ReportSetup report);
	
							//TEMPLATE_CONFIG_SETUP  (CHILD ENTITY)
	
	// ENTITY -> DTO 
	TemplateConfigSetupDto mapToTemplateConfigSetupDto(TemplateConfigSetup entity);

	// DTO -> ENTITY 
	TemplateConfigSetup mapToTemplateConfigSetupEntity(TemplateConfigSetupDto dto, TemplateSetup template);
	
	
							//WORKSTATION (CHILD ENTITY)
	
	// ENTITY -> DTO
	WorkstationDto mapToWorkstationDto(Workstation entity);
	
	// DTO -> ENTITY
	Workstation mapToWorkstationEntity(WorkstationDto dto,OfficeDetails office);
	
	/* 	################################################################################################################################## */
									// MAPPING ENTITY 
	/* 	################################################################################################################################## */
							
	
									//APP_MODULE
	// ENTITY -> DTO 
	AppModuleDto mapToAppModuleDto(AppModule entity);
	
	// DTO -> ENTITY 
	AppModule mapToAppModuleEntity(AppModuleDto dto,  AppSetup app, ModuleSetup modul);
	
	
									// APP_REPORT
	// ENTITY -> DTO 
	AppReportDto mapToAppReportDto(AppReport entity);

	// DTO -> ENTITY 
	AppReport mapToAppReportEntity( AppReportDto dto,  AppSetup app,  ReportSetup report);
									
	
									//APP_TEMPLATE
	
	// ENTITY -> DTO 
	AppTemplateDto mapToAppTemplateDto(AppTemplate entity);
	
	// DTO -> ENTITY 
	AppTemplate mapToAppTemplateEntity(AppTemplateDto dto, AppSetup app, TemplateSetup template);

	
								// USER_PRIVILEGE
	// ENTITY -> DTO 
	UserPrivilegeDto mapToUserPrivilegeDto(UserPrivilege entity);

	// DTO -> ENTITY 
	UserPrivilege mapToUserPrivilegeEntity(UserPrivilegeDto dto, UserSetup user, PrivilegeSetup privilege);
	
	/* 	################################################################################################################################## */
									/* 	HELPER METHODS */
	/* 	################################################################################################################################## */
	
		/* Master Entity */
		void updateAppSetupEntity(AppSetupDto dto, AppSetup entity);
		void updateModuleSetupEntity(ModuleSetupDto dto, ModuleSetup entity);
		void updateReportSetupEntity( ReportSetupDto dto,  ReportSetup entity);
		void updateTemplateSetupEntity(TemplateSetupDto dto, TemplateSetup entity);
		void updatePrivilegeSetupEntity(PrivilegeSetupDto dto, PrivilegeSetup entity);
		void updateUserSetupEntity(UserSetupDto dto, UserSetup entity);
		void updateOfficeDetailsEntity(	OfficeDetailsDto dto, OfficeDetails entity);
		
		/* Child Entity */
		void updateSubModuleSetupEntity(SubModuleSetupDto dto, SubModuleSetup entity, ModuleSetup module);
		void updateSubOptionSetupEntity(SubOptionSetupDto dto, SubOptionSetup entity, ModuleSetup module, SubModuleSetup subModule);
		void updateSubReportSetupEntity(SubReportSetupDto dto, SubReportSetup entity, ReportSetup report);
		void updateTemplateConfigSetupEntity(TemplateConfigSetupDto dto, TemplateConfigSetup entity, TemplateSetup template);
		void updateWorkstationEntity(WorkstationDto dto, Workstation entity, OfficeDetails office);
		
		/* Mapping Entity */
		void updateAppModuleEntity(AppModuleDto dto, AppModule entity, AppSetup app, ModuleSetup module);
		void updateAppReportEntity(AppReportDto dto, AppReport entity, AppSetup app, ReportSetup report);
		void updateAppTemplateEntity(AppTemplateDto dto, AppTemplate entity, AppSetup app, TemplateSetup template);
		void updateUserPrivilegeEntity(UserPrivilegeDto dto, UserPrivilege entity, UserSetup user,	PrivilegeSetup privilege);
		 
		
		
		String cleanName(String name);
	/* 	################################################################################################################################## */

	
	
	
}
```

### Mapping example: AppSetup

```java
public AppSetupDto mapToAppSetupDto(AppSetup entity) {
		if (entity == null) {
			return null;
		}

		return modelMapper.map(entity, AppSetupDto.class);
	}
```

```java
public AppSetup mapToAppSetupEntity(AppSetupDto dto) {
		if (dto == null) {
			return null;
		}

		return modelMapper.map(dto, AppSetup.class);
	}
```

```java
public void updateAppSetupEntity(AppSetupDto dto, AppSetup entity) {
		if (dto == null || entity == null) {
			return;
		}

		entity.setAppName(dto.getAppName());
		entity.setAppTitleEn(dto.getAppTitleEn());
		entity.setAppTitleAr(dto.getAppTitleAr());
		entity.setAppDescription(dto.getAppDescription());
		entity.setStatus(dto.getStatus());
		entity.setColorCode(dto.getColorCode());
		entity.setAppCode(dto.getAppCode());
		entity.setEmojiCode(dto.getEmojiCode());
		entity.setUpdatedBy(dto.getUpdatedBy());
	}
```

### Mapping example: SubModuleSetup

```java
public SubModuleSetupDto mapToSubModuleSetupDto(SubModuleSetup entity) {
		if (entity == null) {
			return null;
		}

		SubModuleSetupDto dto = modelMapper.map(entity, SubModuleSetupDto.class);

		if (entity.getModuleSetup() != null) {
			dto.setModuleId(entity.getModuleSetup().getModuleId());
		}

		return dto;
	}
```

```java
public SubModuleSetup mapToSubModuleSetupEntity(SubModuleSetupDto dto, ModuleSetup module) {
		if (dto == null) {
			return null;
		}

		SubModuleSetup entity = modelMapper.map(dto, SubModuleSetup.class);

		entity.setModuleSetup(module);

		return entity;
	}
```

```java
public void updateSubModuleSetupEntity(SubModuleSetupDto dto, SubModuleSetup entity, ModuleSetup module) {
		if (dto == null || entity == null) {
			return;
		}

		entity.setSubModuleNameEn(dto.getSubModuleNameEn());
		entity.setSubModuleNameAr(dto.getSubModuleNameAr());
		entity.setSubModuleCode(dto.getSubModuleCode());

		entity.setFontIcon(dto.getFontIcon());
		entity.setUrlLink(dto.getUrlLink());

		entity.setStatus(dto.getStatus());
		entity.setSubOptionStatus(dto.getSubOptionStatus());
		entity.setDisplayStatus(dto.getDisplayStatus());

		entity.setOrderNo(dto.getOrderNo());
		entity.setEmojiCode(dto.getEmojiCode());

		entity.setUpdatedBy(dto.getUpdatedBy());

		// Update parent relationship
		entity.setModuleSetup(module);
	}
```

### Mapping example: SubOptionSetup

```java
public SubOptionSetupDto mapToSubOptionSetupDto(SubOptionSetup entity)
	{
		if (entity == null)
		{
			return null;
		}

		SubOptionSetupDto dto =
				modelMapper.map(entity, SubOptionSetupDto.class);

		if (entity.getModuleSetup() != null)
		{
			dto.setModuleId(entity.getModuleSetup().getModuleId());
		}

		if (entity.getSubModuleSetup() != null)
		{
			dto.setSubModuleId(entity.getSubModuleSetup().getSubModuleId());
		}

		return dto;
	}
```

```java
public SubOptionSetup mapToSubOptionSetupEntity(SubOptionSetupDto dto, ModuleSetup module,
			SubModuleSetup subModule) {
		if (dto == null) {
			return null;
		}

		SubOptionSetup entity = modelMapper.map(dto, SubOptionSetup.class);

		entity.setModuleSetup(module);
		entity.setSubModuleSetup(subModule);

		return entity;
	}
```

```java
public void updateSubOptionSetupEntity(
			SubOptionSetupDto dto,
			SubOptionSetup entity,
			ModuleSetup module,
			SubModuleSetup subModule)
	{
		if (dto == null || entity == null)
		{
			return;
		}

		entity.setOptionNameEn(dto.getOptionNameEn());
		entity.setOptionNameAr(dto.getOptionNameAr());

		entity.setSubOptionCode(dto.getSubOptionCode());

		entity.setOptionLabel(dto.getOptionLabel());

		entity.setUrlLink(dto.getUrlLink());

		entity.setFontIcon(dto.getFontIcon());

		entity.setOptionType(dto.getOptionType());

		entity.setStatus(dto.getStatus());

		entity.setDisplayStatus(dto.getDisplayStatus());

		entity.setOrderNo(dto.getOrderNo());

		entity.setDescription(dto.getDescription());

		entity.setUpdatedBy(dto.getUpdatedBy());

		// Parent Relationship
		entity.setModuleSetup(module);
		entity.setSubModuleSetup(subModule);
	}
```

### Mapping example: AppModule

```java
public AppModuleDto mapToAppModuleDto(AppModule entity) {
		if (entity == null) {
			return null;
		}
		AppModuleDto dto = modelMapper.map(entity, AppModuleDto.class);

		if (entity.getAppToModule() != null) {
			dto.setAppId(entity.getAppToModule().getAppId());
		}

		if (entity.getModuleToApp() != null) {
			dto.setModuleId(entity.getModuleToApp().getModuleId());
		}

		return dto;
	}
```

```java
public AppModule mapToAppModuleEntity(AppModuleDto dto, AppSetup app, ModuleSetup module) {
		if (dto == null) {
			return null;
		}

		AppModule entity = new AppModule();

		entity.setId(dto.getId());

		entity.setStatus(dto.getStatus());

		entity.setAppToModule(app);

		entity.setModuleToApp(module);

		return entity;
	}
```

```java
public void updateAppModuleEntity(AppModuleDto dto, AppModule entity, AppSetup app, ModuleSetup module) {
		if (dto == null || entity == null) {
			return;
		}

		entity.setStatus(dto.getStatus());
		entity.setAppToModule(app);
		entity.setModuleToApp(module);
	}
```

### Mapping example: UserPrivilege

```java
public UserPrivilegeDto mapToUserPrivilegeDto(UserPrivilege entity) {
		if (entity == null) {
			return null;
		}

		UserPrivilegeDto dto = modelMapper.map(entity, UserPrivilegeDto.class);

		if (dto == null) {
			return null;
		}

		if (entity.getUserToPrivilege() != null) {
			dto.setUserId(entity.getUserToPrivilege().getUserId());
		}

		if (entity.getPrivilegeToUser() != null) {
			dto.setPrivilegeId(entity.getPrivilegeToUser().getPrivilegeId());
		}

		return dto;
	}
```

```java
public UserPrivilege mapToUserPrivilegeEntity(UserPrivilegeDto dto, UserSetup user, PrivilegeSetup privilege) {
		if (dto == null) {
			return null;
		}

		UserPrivilege entity = modelMapper.map(dto, UserPrivilege.class);

		entity.setUserToPrivilege(user);
		entity.setPrivilegeToUser(privilege);

		return entity;
	}
```

```java
public void updateUserPrivilegeEntity(UserPrivilegeDto dto, UserPrivilege entity, UserSetup user,
			PrivilegeSetup privilege) {
		if (dto == null || entity == null) {
			return;
		}

		entity.setStatus(dto.getStatus());
		entity.setUserToPrivilege(user);
		entity.setPrivilegeToUser(privilege);
	}
```

### Mapping example: UserSetup

```java
public UserSetupDto mapToUserSetupDto(UserSetup entity) {
		if (entity == null) {
			return null;
		}

		UserSetupDto dto = modelMapper.map(entity, UserSetupDto.class);

		// Entity stores LocalDateTime
		// DTO expects LocalDate
		if (entity.getDob() != null) {
			dto.setDob(entity.getDob().toLocalDate());
		}

		return dto;
	}
```

```java
public UserSetup mapToUserSetupEntity(UserSetupDto dto) {
		if (dto == null) {
			return null;
		}

		UserSetup entity = modelMapper.map(dto, UserSetup.class);

		/*
		 * DOB conversion is handled inside UserServiceImpl.
		 *
		 * userSetup.setDob(dto.getDob().atStartOfDay());
		 */

		return entity;
	}
```

```java
public void updateUserSetupEntity(UserSetupDto dto, UserSetup entity) {
		if (dto == null || entity == null) {
			return;
		}

		entity.setUserLabel(dto.getUserLabel());
		entity.setUserNameEn(dto.getUserNameEn());
		entity.setUserNameAr(dto.getUserNameAr());
		entity.setPassword(dto.getPassword());
		entity.setMilitaryId(dto.getMilitaryId());
		entity.setCivilId(dto.getCivilId());
		entity.setStatus(dto.getStatus());
		entity.setSysuid(dto.getSysuid());
		entity.setUserRank(dto.getUserRank());
		entity.setUnitCode(dto.getUnitCode());
		entity.setUnit(dto.getUnit());
		entity.setGender(dto.getGender());
		entity.setUpdatedBy(dto.getUpdatedBy());
		//entity.setDob(dto.getDob().atStartOfDay());
	}
```

## 6. Repository and service implementation
Use JpaRepository<Entity, Long> where the actual ID is Long. JPQL references Java properties; SQL references physical columns. Use named parameters and never concatenate user input into SQL. Use Optional for single-row lookups, and ResourceNotFoundException for missing records. The AppSetup service selects four page queries depending on whether keyword and status are empty, normalizes inputs, clamps size to 100 and maps Page<Entity> to Page<DTO>. Soft deletion sets deletedStatus Y, deletedBy, deletion timestamp and updatedBy; normal queries exclude deleted rows. Status Y/N is distinct from deletion and display status. Hard deletion is separate and must be authorized. For new code derive audit identity from authenticated principal rather than trusting DTO fields.

### Reference vertical slice: AppSetup
The following source excerpts form a working-pattern reference, not a guarantee of compilation in a different project.

#### `AppSetupDto.java`

```java
package kw.kng.eclinic.dto.core;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class AppSetupDto 
{
	
	/* 	################################################################################################################################## */
				// MASTER ENTITY -> PARENT
	/* 	################################################################################################################################## */

	
	
	private Long appId;
	private String appName;
	private String appTitleEn;
	private String appTitleAr;
	private String appDescription;
	private String status = "Y";
	private String colorCode;
	private String appCode;
	private String emojiCode;
	private Long createdBy;
	private Long updatedBy;
	private String displayStatus="Y";
	private Long orderNo;

	// -----------------------------------------------------------------------------
	/* SOFT DELETION */ 

	@NotBlank(message = "Deleted Status is required")
	private String deletedStatus ="N";
	private Long deletedBy;
	private LocalDateTime deletionDateTimeStamp;

	// -----------------------------------------------------------------------------


	
	
}
```

#### `AppSetupRepo.java`

```java
package kw.kng.eclinic.repo.jpa.core;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kw.kng.eclinic.entity.core.AppSetup;


public interface AppSetupRepo extends JpaRepository<AppSetup, Long> 
{
	
	/* 	################################################################################################################################## */
						// MASTER ENTITY -> PARENT
	/* 	################################################################################################################################## */

	
	
	// ###########################################################################################################################
										// Legacy Support - Do not delete
	// Existing legacy methods retained for backward compatibility.
	// New methods should not be added here. 
	
	 List<AppSetup> findAll();
	 
	 
	 @Query("SELECT a.appId FROM AppSetup a WHERE a.appId = :id AND a.status = :status")
	 Long findAppId(@Param("id") Long id, @Param("status") String status);
	 
	 @Query("SELECT a FROM AppSetup a WHERE a.appId = :id AND a.status = :status")
	 List<AppSetup> findByAppId_status(@Param("id") Long id, @Param("status") String status);
	 
	 
	 Optional<AppSetup> findByAppIdAndStatus(Long appId, String status);
	 
	 // ###########################################################################################################################
										// Count Methods
	 
	 /*
		 * Counts only non-deleted records.
		 */
		@Query(
				"SELECT COUNT(a) " +
				"FROM AppSetup a " +
				"WHERE a.status = :status " +
				"AND a.deletedStatus = 'N'"
		)
		long countByStatus(@Param("status") String status);


		@Query(
				"SELECT COUNT(a) " +
				"FROM AppSetup a " +
				"WHERE a.deletedStatus = 'N'"
		)
		long countNonDeleted();
	// ###########################################################################################################################
	
	// ###########################################################################################################################
										// CRUD Lookup Methods
	 

		/*
		 * Normal details and update lookup.
		 */
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.appId = :appId " +
				"AND a.deletedStatus = 'N'"
		)
		Optional<AppSetup> findNonDeletedById(
				@Param("appId") Long appId);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appName) = UPPER(:appName) " +
				"AND a.deletedStatus = 'N'"
		)
		Optional<AppSetup> findNonDeletedByAppName(
				@Param("appName") String appName);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appCode) = UPPER(:appCode) " +
				"AND a.deletedStatus = 'N'"
		)
		Optional<AppSetup> findNonDeletedByAppCode(
				@Param("appCode") String appCode);


		/*
		 * Existing method names retained where practical.
		 * These now return only non-deleted records.
		 */
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.appName = :appName " +
				"AND a.deletedStatus = 'N'"
		)
		AppSetup findByAppName(
				@Param("appName") String appName);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.appCode = :appCode " +
				"AND a.deletedStatus = 'N'"
		)
		AppSetup findByAppCode(
				@Param("appCode") String appCode);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.appId = :appId " +
				"AND a.deletedStatus = 'N'"
		)
		AppSetup findByAppId(
				@Param("appId") Long appId);
	
	// ###########################################################################################################################
		
	// ###########################################################################################################################
										// VALIDATION Methods
	 

		/*
		 * Validation checks only normal, non-deleted records.
		 */

		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appName) = UPPER(:appName) " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppName(@Param("appName") String appName);


		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appCode) = UPPER(:appCode) " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppCode(@Param("appCode") String appCode);


		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appTitleEn) = UPPER(:appTitleEn) " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppTitleEn(@Param("appTitleEn") String appTitleEn);
	
		/*
		 * Validation methods for update operations.
		 * The current entity is excluded from duplicate checks.
		 */

		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appName) = UPPER(:appName) " +
				"AND a.appId <> :appId " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppNameIgnoreCaseAndAppIdNot(
				@Param("appName") String appName,
				@Param("appId") Long appId);


		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appCode) = UPPER(:appCode) " +
				"AND a.appId <> :appId " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppCodeIgnoreCaseAndAppIdNot(
				@Param("appCode") String appCode,
				@Param("appId") Long appId);


		@Query(
				"SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
				"FROM AppSetup a " +
				"WHERE UPPER(a.appTitleEn) = UPPER(:appTitleEn) " +
				"AND a.appId <> :appId " +
				"AND a.deletedStatus = 'N'"
		)
		boolean existsByAppTitleEnIgnoreCaseAndAppIdNot(
				@Param("appTitleEn") String appTitleEn,
				@Param("appId") Long appId);
		
		
		
	// ###########################################################################################################################
		
	// ###########################################################################################################################
											// Status Methods:
	 
		/*
		 * Status values:
		 * Y = Active
		 * N = Inactive
		 *
		 * Soft-deleted records are excluded.
		 */
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.status = :status " +
				"AND a.deletedStatus = 'N'"
		)
		List<AppSetup> findByStatus(@Param("status") String status);
	
		@Query(
				"SELECT a.appId " +
				"FROM AppSetup a " +
				"WHERE a.appId = :id " +
				"AND a.status = :status " +
				"AND a.deletedStatus = 'N'"
		)
		Long findNonDeletedAppId(
				@Param("id") Long id,
				@Param("status") String status);
		
		
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.appId = :id " +
				"AND a.status = :status " +
				"AND a.deletedStatus = 'N'"
		)
		List<AppSetup> findNonDeletedByAppIdAndStatus(
				@Param("id") Long id,
				@Param("status") String status);
		
	// ###########################################################################################################################
											// Authentication / Business Methods:

	 
	 
	 
	// ###########################################################################################################################
	
	// ###########################################################################################################################
												// Search Method:
	 
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE LOWER(a.appTitleEn) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
				"AND a.deletedStatus = 'N'"
		)
		List<AppSetup> findByAppTitleEnContainingIgnoreCase(
				@Param("keyword") String keyword);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE LOWER(a.appTitleAr) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
				"AND a.deletedStatus = 'N'"
		)
		List<AppSetup> findByAppTitleArContainingIgnoreCase(
				@Param("keyword") String keyword);
	// ###########################################################################################################################
		
	// ###########################################################################################################################
											// Ordering Methods:
	
		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.deletedStatus = 'N' " +
				"ORDER BY a.appTitleEn ASC"
		)
		List<AppSetup> findAllByOrderByAppTitleEnAsc();


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.deletedStatus = 'N' " +
				"ORDER BY a.appCode ASC"
		)
		List<AppSetup> findAllByOrderByAppCodeAsc();
	// ###########################################################################################################################
		
	// ###########################################################################################################################
	 										// PAGINATION Methods:
	 
	 

		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.deletedStatus = 'N' " +
				"ORDER BY a.orderNo ASC, a.appId ASC"
		)
		Page<AppSetup> findAllByOrderByOrderNoAscAppIdAsc(Pageable pageable);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.status = :status " +
				"AND a.deletedStatus = 'N' " +
				"ORDER BY a.orderNo ASC, a.appId ASC"
		)
		Page<AppSetup> findByStatusOrderByOrderNoAscAppIdAsc(
				@Param("status") String status,
				Pageable pageable);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.deletedStatus = 'N' " +
				"AND (" +
					"LOWER(a.appName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appTitleEn) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appTitleAr) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
				") " +
				"ORDER BY a.orderNo ASC, a.appId ASC"
		)
		Page<AppSetup> searchByKeyword(
				@Param("keyword") String keyword,
				Pageable pageable);


		@Query(
				"SELECT a " +
				"FROM AppSetup a " +
				"WHERE a.status = :status " +
				"AND a.deletedStatus = 'N' " +
				"AND (" +
					"LOWER(a.appName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appTitleEn) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
					"OR LOWER(a.appTitleAr) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
				") " +
				"ORDER BY a.orderNo ASC, a.appId ASC"
		)
		Page<AppSetup> searchByStatusAndKeyword(
				@Param("status") String status,
				@Param("keyword") String keyword,
				Pageable pageable);




	    Page<AppSetup> findByAppNameContainingIgnoreCaseOrAppCodeContainingIgnoreCaseOrAppTitleEnContainingIgnoreCaseOrAppTitleArContainingIgnoreCaseOrderByOrderNoAscAppIdAsc(
	            String appName,
	            String appCode,
	            String appTitleEn,
	            String appTitleAr,
	            Pageable pageable);

	    Page<AppSetup> findByStatusAndAppNameContainingIgnoreCaseOrStatusAndAppCodeContainingIgnoreCaseOrStatusAndAppTitleEnContainingIgnoreCaseOrStatusAndAppTitleArContainingIgnoreCaseOrderByOrderNoAscAppIdAsc(
	            String status1,
	            String appName,
	            String status2,
	            String appCode,
	            String status3,
	            String appTitleEn,
	            String status4,
	            String appTitleAr,
	            Pageable pageable);
	
	    
	    
	 // ###########################################################################################################################
		
	 
}
```

#### `AppSetupService.java`

```java
package kw.kng.eclinic.service.core;

import java.util.List;

import org.springframework.data.domain.Page;

import kw.kng.eclinic.dto.core.AppSetupDto;

public interface AppSetupService {

	List<AppSetupDto> get_Apps_all();

	List<AppSetupDto> get_Apps_Active();

	List<AppSetupDto> get_Apps_InActive();

	AppSetupDto get_AppsByAppName(String appName);

	/*
	 * #############################################################################
	 * #####################################################
	 */
	/* CRUD */

	AppSetupDto create_AppSetup(AppSetupDto appSetupDto);

	AppSetupDto get_AppSetup_ById(Long id);

	AppSetupDto update_AppSetup_ById(Long id, AppSetupDto appSetupDto);

	void delete_AppSetup_ById(Long id);

	void softDelete_AppSetup_ById(Long appId, Long deletedBy);
	/*
	 * #############################################################################
	 * #####################################################
	 */

	/*
	 * #############################################################################
	 * #####################################################
	 */

	Long findAppIdsByStatus_Active(Long id);

	Long findAppIdsByStatus_InActive(Long id);
	/*
	 * #############################################################################
	 * #####################################################
	 */

	/*
	 * #############################################################################
	 * #####################################################
	 */

	/* HIERARCHY CODE */

	List<AppSetupDto> get_App_by_appId_ACTIVE_HIERARCHY(Long appId); // APP -> HIERARCHY -> USE ME

	List<AppSetupDto> get_App_by_appId_INACTIVE_HIERARCHY(Long appId);

	/*
	 * #############################################################################
	 * #####################################################
	 */

	/*
	 * #############################################################################
	 * #####################################################
	 */

	/* PAGINATIONS */
	Page<AppSetupDto> get_AppSetup_Page(String keyword, String status, int page, int size);

	/*
	 * #############################################################################
	 * #####################################################
	 */

}
```

#### `AppSetupServiceImpl.java`

```java
package kw.kng.eclinic.service.core;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import kw.kng.eclinic.dto.core.AppSetupDto;
import kw.kng.eclinic.entity.core.AppSetup;
import kw.kng.eclinic.repo.jpa.core.AppSetupRepo;
import kw.kng.prerequisites.exceptions.ResourceNotFoundException;

@Service
public class AppSetupServiceImpl implements AppSetupService {

	// ------------------------------------------------------------------------------------
	private AppSetupRepo a_jpa_repo;
	private MapperService map_srv;

	public AppSetupServiceImpl(AppSetupRepo a_jpa_repo, MapperService map_srv) {
		this.a_jpa_repo = a_jpa_repo;
		this.map_srv = map_srv;
	}
	// ------------------------------------------------------------------------------------

	@Override
	public List<AppSetupDto> get_Apps_all() {
		System.out.println("SERVICE LAYER -> Get All APPS -> START");
		List<AppSetup> appSetup = a_jpa_repo.findAllByOrderByAppTitleEnAsc();
		System.out.println("SERVICE LAYER -> Get Apps All -> END");

		// Transfer ENTITY to DTO
		// return appSetup.stream().map(n -> modelMapper.map(n,
		// AppSetupDto.class)).collect(Collectors.toList());
		return appSetup.stream().map(map_srv::mapToAppSetupDto).collect(Collectors.toList());
	}

	@Override
	public List<AppSetupDto> get_Apps_Active() {
		System.out.println("SERVICE LAYER -> Get All APPS -> ACTIVE -> START");
		List<AppSetup> appSetup = a_jpa_repo.findByStatus("Y");
		System.out.println("Apps Service layer: "+appSetup);
		System.out.println("SERVICE LAYER -> Get All APPS -> ACTIVE -> END");

		// Transfer ENTITY to DTO
		// return appSetup.stream().map(n -> modelMapper.map(n,
		// AppSetupDto.class)).collect(Collectors.toList());
		return appSetup.stream().map(map_srv::mapToAppSetupDto).collect(Collectors.toList());
	}

	@Override
	public List<AppSetupDto> get_Apps_InActive() {
		System.out.println("SERVICE LAYER -> Get All APPS -> INACTIVE -> START");
		List<AppSetup> appSetup = a_jpa_repo.findByStatus("N");
		System.out.println("SERVICE LAYER -> Get All APPS -> INACTIVE -> END");

		// Transfer ENTITY to DTO
		// return appSetup.stream().map(n -> modelMapper.map(n,
		// AppSetupDto.class)).collect(Collectors.toList());
		return appSetup.stream().map(map_srv::mapToAppSetupDto).collect(Collectors.toList());
	}

	@Override
	public AppSetupDto get_AppsByAppName(String appName) {
		System.out.println("SERVICE LAYER -> Get App by `appName` -> get_AppsByAppName -> START");
		AppSetup appSetup = a_jpa_repo.findNonDeletedByAppName(appName)
				.orElseThrow(() -> new ResourceNotFoundException("APP with name: " + appName + " not found in DB !!!"));
		System.out.println("OUTPUT: " + appSetup);

		System.out.println("SERVICE LAYER -> Get App by `appName` -> get_AppsByAppName -> END");
		// return modelMapper.map(appSetup, AppSetupDto.class);
		return map_srv.mapToAppSetupDto(appSetup);
	}

	@Override
	public Long findAppIdsByStatus_Active(Long id) {
		System.out.println("SERVICE LAYER -> findAppIdsByStatus_Active -> START");
		System.out.println("SERVICE LAYER -> findAppIdsByStatus_Active -> END");
		return a_jpa_repo.findNonDeletedAppId(id, "Y");
	}

	@Override
	public Long findAppIdsByStatus_InActive(Long id) {
		System.out.println("SERVICE LAYER -> findAppIdsByStatus_InActive -> START");
		System.out.println("SERVICE LAYER -> findAppIdsByStatus_InActive -> END");
		return a_jpa_repo.findNonDeletedAppId(id, "N");
	}

	/*
	 * #############################################################################
	 * #####################################################
	 */
	/* HIERARCHY CODE -> START */
	@Override
	public List<AppSetupDto> get_App_by_appId_ACTIVE_HIERARCHY(Long appId) // APP -> Hierarchy Structure -> USE ME
	{
		System.out.println("SERVICE LAYER -> get_App_by_appId_Active -> START");

		List<AppSetup> appSetupList = a_jpa_repo.findNonDeletedByAppIdAndStatus(appId, "Y");

		System.out.println("SERVICE LAYER -> get_Module_by_moduleList_ACTIVE_HIERARCHY -> END");
		// return appSetupList.stream().map(n -> modelMapper.map(n,
		// AppSetupDto.class)).collect(Collectors.toList());
		return appSetupList.stream().map(map_srv::mapToAppSetupDto).collect(Collectors.toList());
	}

	@Override
	public List<AppSetupDto> get_App_by_appId_INACTIVE_HIERARCHY(Long appId) {
		System.out.println("SERVICE LAYER -> get_App_by_appId_InActive -> START");

		List<AppSetup> appSetupList = a_jpa_repo.findNonDeletedByAppIdAndStatus(appId, "N");

		System.out.println("SERVICE LAYER -> get_Module_by_moduleList_ACTIVE_HIERARCHY -> END");
		return appSetupList.stream().map(map_srv::mapToAppSetupDto).collect(Collectors.toList());
	}
	/* HIERARCHY CODE -> END */
	/*
	 * #############################################################################
	 * #####################################################
	 */

	// ##################################################################################################################################
	/* CRUD */

	@Override
	public AppSetupDto create_AppSetup(AppSetupDto appSetupDto) {
		System.out.println("SERVICE LAYER -> Create App -> createAppSetup -> START");
		// Transfer DTO to Entity Class
		AppSetup appSetup = map_srv.mapToAppSetupEntity(appSetupDto);

		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> AppSetup -> POST -> PASS -> " + appSetup);
		System.out.println("---------------------------------------------- ");

		// Save the APP details in PERSISTENCE layer
		AppSetup savedAppSetup = a_jpa_repo.save(appSetup);

		// Transfer ENTITY to DTO
		/* return modelMapper.map(savedAppSetup, AppSetupDto.class); */
		return map_srv.mapToAppSetupDto(savedAppSetup);
	}

	@Override
	public AppSetupDto get_AppSetup_ById(Long id) {
		// Find the specific APP from persistence using ID. If not found throw
		// ResourceNotFoundException
		AppSetup appSetup = a_jpa_repo.findNonDeletedById(id)
									  .orElseThrow(() -> new ResourceNotFoundException("APP with id: " + id + " not found in DB !!!"));
		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> AppSetup get by id -> GET -> PASS -> " + appSetup);
		System.out.println("---------------------------------------------- ");

		return map_srv.mapToAppSetupDto(appSetup);
	}

	@Override
	public AppSetupDto update_AppSetup_ById(Long id, AppSetupDto appSetupDto) {

		// Find the specific APP from persistence using ID. If not found throw
		// ResourceNotFoundException
		AppSetup appSetup = a_jpa_repo.findNonDeletedById(id)
									  .orElseThrow(() -> new ResourceNotFoundException("APP with id: " + id + " not found in DB !!!"));

		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> AppSetup -> PUT -> PASS -> " + appSetup);
		System.out.println("---------------------------------------------- ");

		map_srv.updateAppSetupEntity(appSetupDto, appSetup);

		AppSetup updateAppSetup = a_jpa_repo.save(appSetup);

		return map_srv.mapToAppSetupDto(updateAppSetup);
	}

	// HARD DELETION
	@Override
	public void delete_AppSetup_ById(Long id) {
		System.out.println("SERVICE LAYER -> delete_AppSetup_ById -> START");

		// Find the specific APP from persistence using ID. If not found throw
		// ResourceNotFoundException
		AppSetup appSetup = a_jpa_repo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("App with id: " + id + " not found in DB !!!"));
		a_jpa_repo.delete(appSetup);

	}

	// SOFT DELETION
	@Override
	public void softDelete_AppSetup_ById(Long appId, Long deletedBy) {
		AppSetup entity = a_jpa_repo.findById(appId)
				.orElseThrow(() -> new ResourceNotFoundException("APP with id: " + appId + " not found in DB !!!"));

		if ("Y".equalsIgnoreCase(entity.getDeletedStatus())) {
			throw new IllegalArgumentException("APP with id: " + appId + " is already deleted.");
		}

		entity.setDeletedStatus("Y");
		entity.setDeletedBy(deletedBy);
		entity.setDeletionDateTimeStamp(LocalDateTime.now());
		entity.setUpdatedBy(deletedBy);

		a_jpa_repo.save(entity);
	}

	// ##################################################################################################################################

	// ##################################################################################################################################

	@Override
	public Page<AppSetupDto> get_AppSetup_Page(String keyword, String status, int page, int size) {
		String safeKeyword = keyword == null ? "" : keyword.trim();
		String safeStatus = status == null ? "" : status.trim().toUpperCase();

		int safePage = page < 0 ? 0 : page;
		int safeSize = size < 1 ? 10 : size;

		if (safeSize > 100) {
			safeSize = 100;
		}

		Pageable pageable = PageRequest.of(safePage, safeSize);

		Page<AppSetup> entityPage;

		if (safeKeyword.isEmpty() && safeStatus.isEmpty()) {
			entityPage = a_jpa_repo.findAllByOrderByOrderNoAscAppIdAsc(pageable);
		} else if (safeKeyword.isEmpty()) {
			entityPage = a_jpa_repo.findByStatusOrderByOrderNoAscAppIdAsc(safeStatus, pageable);
		} else if (safeStatus.isEmpty()) {
			entityPage = a_jpa_repo.searchByKeyword(safeKeyword,pageable);
		} else {
			entityPage = a_jpa_repo.searchByStatusAndKeyword(safeStatus, safeKeyword, pageable);
		}

		return entityPage.map(map_srv::mapToAppSetupDto);
	}

	// ##################################################################################################################################

}
```

#### `AppSetupRest.java`

```java
package kw.kng.eclinic.rest.core;

import java.util.List;

import javax.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.eclinic.dto.core.AppSetupDto;
import kw.kng.eclinic.service.core.AppSetupService;

@RestController
@RequestMapping("/itehs_app_setup_rest")
public class AppSetupRest 
{
	
	// #######################################################################################################################

	private AppSetupService app_srv;

	public AppSetupRest(AppSetupService app_srv) {
		this.app_srv = app_srv;
	}
	// #######################################################################################################################

	@GetMapping("/all")
	public ResponseEntity<List<AppSetupDto>> get_Apps_All() {
		System.out.println("REST CONTROLLER -> get_Apps_All -> START");

		List<AppSetupDto> appList = app_srv.get_Apps_all();

		System.out.println("REST CONTROLLER -> get_Apps_All -> END");

		return ResponseEntity.ok(appList);
	}

	@GetMapping("/active")
	public ResponseEntity<List<AppSetupDto>> get_Apps_Active() {
		System.out.println("REST CONTROLLER -> get_Apps_Active -> START");

		List<AppSetupDto> appList = app_srv.get_Apps_Active();

		System.out.println("REST CONTROLLER -> get_Apps_Active -> END");

		return ResponseEntity.ok(appList);
	}

	@GetMapping("/inactive")
	public ResponseEntity<List<AppSetupDto>> get_Apps_InActive() {
		System.out.println("REST CONTROLLER -> get_Apps_InActive -> START");

		List<AppSetupDto> appList = app_srv.get_Apps_InActive();

		System.out.println("REST CONTROLLER -> get_Apps_InActive -> END");

		return ResponseEntity.ok(appList);
	}

	@GetMapping("/app_name/{appName}")
	public ResponseEntity<AppSetupDto> get_AppsByAppName(@PathVariable String appName) {
		System.out.println("REST CONTROLLER -> get_AppsByAppName -> START");

		AppSetupDto dto = app_srv.get_AppsByAppName(appName);

		System.out.println("REST CONTROLLER -> get_AppsByAppName -> END");

		return ResponseEntity.ok(dto);
	}

	@GetMapping("/active/id/{id}")
	public ResponseEntity<Long> findAppIdsByStatus_Active(@PathVariable Long id) {
		System.out.println("REST CONTROLLER -> findAppIdsByStatus_Active -> START");

		Long appId = app_srv.findAppIdsByStatus_Active(id);

		System.out.println("REST CONTROLLER -> findAppIdsByStatus_Active -> END");

		return ResponseEntity.ok(appId);
	}

	@GetMapping("/inactive/id/{id}")
	public ResponseEntity<Long> findAppIdsByStatus_InActive(@PathVariable Long id) {
		System.out.println("REST CONTROLLER -> findAppIdsByStatus_InActive -> START");

		Long appId = app_srv.findAppIdsByStatus_InActive(id);

		System.out.println("REST CONTROLLER -> findAppIdsByStatus_InActive -> END");

		return ResponseEntity.ok(appId);
	}

	@GetMapping("/hierarchy/active/{appId}")
	public ResponseEntity<List<AppSetupDto>> get_App_by_appId_ACTIVE_HIERARCHY(@PathVariable Long appId) {
		System.out.println("REST CONTROLLER -> get_App_by_appId_ACTIVE_HIERARCHY -> START");

		List<AppSetupDto> appList = app_srv.get_App_by_appId_ACTIVE_HIERARCHY(appId);

		System.out.println("REST CONTROLLER -> get_App_by_appId_ACTIVE_HIERARCHY -> END");

		return ResponseEntity.ok(appList);
	}

	@GetMapping("/hierarchy/inactive/{appId}")
	public ResponseEntity<List<AppSetupDto>> get_App_by_appId_INACTIVE_HIERARCHY(@PathVariable Long appId) {
		System.out.println("REST CONTROLLER -> get_App_by_appId_INACTIVE_HIERARCHY -> START");

		List<AppSetupDto> appList = app_srv.get_App_by_appId_INACTIVE_HIERARCHY(appId);

		System.out.println("REST CONTROLLER -> get_App_by_appId_INACTIVE_HIERARCHY -> END");

		return ResponseEntity.ok(appList);
	}

	// #######################################################################################################################
	// CRUD
	// #######################################################################################################################

	@PostMapping("/create")
	public ResponseEntity<?> create_AppSetup(@Valid @RequestBody AppSetupDto appSetupDto, BindingResult result) {
		System.out.println("REST API -> APP SETUP CREATE -> START");

		if (result.hasErrors()) {
			return ResponseEntity.badRequest().body(result.getAllErrors());
		}

		try {
			AppSetupDto savedDto = app_srv.create_AppSetup(appSetupDto);

			System.out.println("REST API -> APP SETUP CREATE -> END");

			return ResponseEntity.status(HttpStatus.CREATED).body(savedDto);
		} catch (IllegalArgumentException ex) {
			System.out.println("REST API -> APP SETUP CREATE -> ERROR");

			return ResponseEntity.badRequest().body(ex.getMessage());
		}
	}

	@PutMapping("/update/{appId}")
	public ResponseEntity<?> update_AppSetup(@PathVariable Long appId, @Valid @RequestBody AppSetupDto appSetupDto,
			BindingResult result) {
		System.out.println("REST API -> APP SETUP UPDATE -> START");

		if (result.hasErrors()) {
			return ResponseEntity.badRequest().body(result.getAllErrors());
		}

		appSetupDto.setAppId(appId);

		AppSetupDto updatedDto = app_srv.update_AppSetup_ById(appId, appSetupDto);

		System.out.println("REST API -> APP SETUP UPDATE -> END");

		return ResponseEntity.ok(updatedDto);
	}

	// HARD DELETION
	@DeleteMapping("/delete/{appId}")
	public ResponseEntity<String> delete_AppSetup(@PathVariable Long appId) {
		app_srv.delete_AppSetup_ById(appId);

		return ResponseEntity.ok("App deleted successfully");
	}
	
	// SOFT DELETION
	@DeleteMapping("/delete_soft/{appId}")
	public ResponseEntity<String> softDelete_AppSetup(
			@PathVariable Long appId,
			@RequestParam Long deletedBy)
	{
		System.out.println(
				"REST API -> APP SETUP SOFT DELETE -> START");

		app_srv.softDelete_AppSetup_ById(
				appId,
				deletedBy);

		System.out.println(
				"REST API -> APP SETUP SOFT DELETE -> END");

		return ResponseEntity.ok(
				"App soft deleted successfully");
	}

	@GetMapping("/details/{appId}")
	public ResponseEntity<AppSetupDto> get_AppSetup_ById(@PathVariable Long appId) {
		AppSetupDto dto = app_srv.get_AppSetup_ById(appId);

		return ResponseEntity.ok(dto);
	}
	// #######################################################################################################################

	@GetMapping("/page")
	public ResponseEntity<Page<AppSetupDto>> get_AppSetup_Page(
	        @RequestParam(defaultValue = "") String keyword,
	        @RequestParam(defaultValue = "") String status,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size)
	{
	    System.out.println("REST CONTROLLER -> get_AppSetup_Page -> START");

	    Page<AppSetupDto> result =
	            app_srv.get_AppSetup_Page(
	                    keyword,
	                    status,
	                    page,
	                    size);

	    System.out.println("REST CONTROLLER -> get_AppSetup_Page -> END");

	    return ResponseEntity.ok(result);
	}
	
	
}
```

## 7. Child and association services
Resolve all referenced entities before saving. On update load the existing row, resolve new parents only if reassignment is allowed, then invoke the matching update helper. Enforce unique pairs and parent ownership at service and database levels as appropriate. The following actual implementations show the different workflows.

### SubModuleSetupServiceImpl.java

```java
package kw.kng.eclinic.service.core;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import kw.kng.eclinic.dto.core.SubModuleSetupDto;
import kw.kng.eclinic.entity.core.ModuleSetup;
import kw.kng.eclinic.entity.core.SubModuleSetup;
import kw.kng.eclinic.repo.jpa.core.ModuleSetupRepo;
import kw.kng.eclinic.repo.jpa.core.SubModuleSetupRepo;
import kw.kng.prerequisites.exceptions.ResourceNotFoundException;

@Service
public class SubModuleSetupServiceImpl implements SubModuleSetupService 

{
	// --------------------------------------------------------------------------------------------------------
	private SubModuleSetupRepo sub_jpa_repo;
	private ModuleSetupRepo ms_jpa_repo;
	private ModelMapper modelMapper;
	private MapperService map_srv;
	
	public SubModuleSetupServiceImpl(SubModuleSetupRepo sub_jpa_repo,
			ModuleSetupRepo ms_jpa_repo,
			ModelMapper modelMapper,
			MapperService map_srv)
	{
		this.sub_jpa_repo=sub_jpa_repo;
		this.ms_jpa_repo=ms_jpa_repo;
		this.modelMapper=modelMapper;
		this.map_srv=map_srv;
	}
	// --------------------------------------------------------------------------------------------------------
	
	@Override
	public List<SubModuleSetupDto> get_Sub_ModuleSetup_List_All() 
	{
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_All -> START");
		List<SubModuleSetup> subModuleList = sub_jpa_repo.findAllByOrderByOrderNoAsc();
		
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_All -> END");
		return subModuleList.stream().map(n -> modelMapper.map(n, SubModuleSetupDto.class)).collect(Collectors.toList());
	}


	@Override
	public List<SubModuleSetupDto> get_Sub_ModuleSetup_List_Active() 
	{
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_Active -> START");
		List<SubModuleSetup> subModuleList = sub_jpa_repo.findByStatusOrderByOrderNoAsc("Y");
		
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_Active -> END");
		return subModuleList.stream().map(n -> modelMapper.map(n, SubModuleSetupDto.class)).collect(Collectors.toList());
	}


	@Override
	public List<SubModuleSetupDto> get_Sub_ModuleSetup_List_InActive() 
	{
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_InActive -> START");
		List<SubModuleSetup> subModuleList = sub_jpa_repo.findByStatusOrderByOrderNoAsc("N");
		
		System.out.println("SERVICE LAYER -> get_Sub_ModuleSetup_List_InActive -> END");
		return subModuleList.stream().map(n -> modelMapper.map(n, SubModuleSetupDto.class)).collect(Collectors.toList());
	}


	@Override
	public List<SubModuleSetupDto> get_SubModuleSetup_List_By_ModuleId(List<Long> moduleId) 
	{
		System.out.println("SERVICE LAYER -> get_SubModuleSetup_List_By_ModuleId -> START");
		List<SubModuleSetup> subModuleList = sub_jpa_repo.get_SubModuleSetup_List_Active_OrderByOrderNo(moduleId);
		
		System.out.println("SERVICE LAYER -> get_SubModuleSetup_List_By_ModuleId -> END");
		return subModuleList.stream().map(n -> modelMapper.map(n, SubModuleSetupDto.class)).collect(Collectors.toList());
	}
	
	/* 	################################################################################################################################## */
												/* HIERARCHY CODE -> START */
	@Override
	public List<Long> get_subModuleSetup_ByAppId(Long appId)
	{
		System.out.println("SERVICE LAYER -> get_subModuleSetup_ByAppId -> START");
		List<Long> result = sub_jpa_repo.findActiveSubModuleIdsByAppIdByStatus(appId,"Y","Y");
		System.out.println("SERVICE LAYER -> get_subModuleSetup_ByAppId -> END");
		return result;
	}
	

	@Override
	public List<SubModuleSetupDto> get_SubModule_by_subModuleList_ACTIVE_HIERARCHY(List<Long> moduleId)
	{
		System.out.println("SERVICE LAYER -> get_SubModuleSetup_List_By_ModuleId -> START");
		List<SubModuleSetup> subModuleList = sub_jpa_repo.get_subModuleSetup_List_Active_by_subModuleIds_orderByOrderNo(moduleId,"Y");
		
		System.out.println("SERVICE LAYER -> get_SubModuleSetup_List_By_ModuleId -> END");
		return subModuleList.stream().map(n -> modelMapper.map(n, SubModuleSetupDto.class)).collect(Collectors.toList());
	}
	
	@Override
	public List<SubModuleSetupDto> get_SubModule_by_subModuleList_ACTIVE_HIERARCHY_v2(Long appId) // SUB_MODULE -> HIERARCHY -> USE ME
	{
		System.out.println("SERVICE LAYER -> get_SubModule_by_subModuleList_ACTIVE_HIERARCHY_v2 -> START"); 
		List<Long> sub_module_id_values = get_subModuleSetup_ByAppId(appId);
		List<SubModuleSetupDto> subModuleList = get_SubModule_by_subModuleList_ACTIVE_HIERARCHY(sub_module_id_values);
		System.out.println("SERVICE LAYER -> get_SubModule_by_subModuleList_ACTIVE_HIERARCHY_v2 -> END"); 
		return subModuleList;
	}
												/* HIERARCHY CODE -> END */
	/* 	################################################################################################################################## */
	
	
	/* 	################################################################################################################################## */
															/* CRUD */

	@Override
	public SubModuleSetupDto create_SubModuleSetup(SubModuleSetupDto subModuleSetupDto) 
	{
		System.out.println("SERVICE LAYER -> Create Module -> create_ModuleSetup -> START");
		//Transfer DTO to Entity Class
		SubModuleSetup subModuleSetup = modelMapper.map(subModuleSetupDto, SubModuleSetup.class);
		
		ModuleSetup moduleSetup = ms_jpa_repo.findNonDeletedById(subModuleSetupDto.getModuleId())
											 .orElseThrow(() -> new ResourceNotFoundException("MODULE with id: "	+ subModuleSetupDto.getModuleId()+ " not found"));
		
		subModuleSetup.setModuleSetup(moduleSetup);
		
		//Save the MODULE details in PERSISTENCE layer
		SubModuleSetup savedSubModuleSetup = sub_jpa_repo.save(subModuleSetup);
		
		
		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> SubModuleSetup -> POST -> PASS -> "
				+ subModuleSetup.getSubModuleId() +" "+
				subModuleSetup.getSubModuleNameEn() +" "+ 
				subModuleSetup.getSubModuleNameAr() +" "+
				subModuleSetup.getSubModuleCode() +" "+
				subModuleSetup.getFontIcon() +" "+
				subModuleSetup.getUrlLink() +" "+
				subModuleSetup.getStatus() +" "+
				subModuleSetup.getOrderNo()+" "+
				subModuleSetup.getEmojiCode()+" "+
				subModuleSetup.getModuleSetup().getModuleId()+""
		);
		System.out.println("---------------------------------------------- ");
		
		
		
		SubModuleSetupDto dto = new SubModuleSetupDto();
		dto.setSubModuleId(savedSubModuleSetup.getSubModuleId());
		dto.setSubModuleNameEn(savedSubModuleSetup.getSubModuleNameEn());
		dto.setSubModuleNameAr(savedSubModuleSetup.getSubModuleNameAr());
		dto.setSubModuleCode(savedSubModuleSetup.getSubModuleCode());
		dto.setFontIcon(savedSubModuleSetup.getFontIcon());
		dto.setUrlLink(savedSubModuleSetup.getUrlLink());
		dto.setStatus(savedSubModuleSetup.getStatus());
		dto.setStatus(savedSubModuleSetup.getStatus());
		dto.setOrderNo(savedSubModuleSetup.getOrderNo());
		dto.setEmojiCode(savedSubModuleSetup.getEmojiCode());
		dto.setModuleId(savedSubModuleSetup.getModuleSetup().getModuleId());
		
		//Transfer ENTITY to DTO
		return modelMapper.map(dto, SubModuleSetupDto.class);
	}


	@Override
	public SubModuleSetupDto get_SubModuleSetup_ById(Long id) 
	{
		//Find the specific MODULE from persistence using ID. If not found throw ResourceNotFoundException
		SubModuleSetup subModuleSetup = sub_jpa_repo.findNonDeletedById(id).orElseThrow(() -> new ResourceNotFoundException("SUB_MODULE with id: "+id+" not found in DB !!!"));
				
		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> ModuleSetup get by id -> GET -> PASS -> "
				+ subModuleSetup.getSubModuleId() +" "+
				subModuleSetup.getSubModuleNameEn() +" "+ 
				subModuleSetup.getSubModuleNameAr() +" "+
				subModuleSetup.getSubModuleCode() +" "+
				subModuleSetup.getFontIcon() +" "+
				subModuleSetup.getUrlLink() +" "+
				subModuleSetup.getStatus() +" "+
				subModuleSetup.getOrderNo()+" "+
				subModuleSetup.getEmojiCode()+" "+
				subModuleSetup.getModuleSetup().getModuleId()+""
		);
		System.out.println("---------------------------------------------- ");
				
		SubModuleSetupDto subModuleSetupDto = modelMapper.map(subModuleSetup, SubModuleSetupDto.class);
		
		subModuleSetupDto.setModuleId(subModuleSetup.getModuleSetup().getModuleId());
		
		return subModuleSetupDto;
				
				
	}


	@Override
	public SubModuleSetupDto update_SubModuleSetup_ById(Long id, SubModuleSetupDto subModuleSetupDto) 
	{
		//Find the specific SUB_MODULE from persistence using ID. If not found throw ResourceNotFoundException
		SubModuleSetup subModuleSetup = sub_jpa_repo.findNonDeletedById(id).orElseThrow(() -> new ResourceNotFoundException("SUB_MODULE with id: "+id+" not found in DB !!!"));
		
		System.out.println("---------------------------------------------- ");
		System.out.println("Service Layer -> ModuleSetup -> PUT -> PASS -> "
				+ subModuleSetup.getSubModuleId() +" "+
				subModuleSetup.getSubModuleNameEn() +" "+ 
				subModuleSetup.getSubModuleNameAr() +" "+
				subModuleSetup.getSubModuleCode() +" "+
				subModuleSetup.getFontIcon() +" "+
				subModuleSetup.getUrlLink() +" "+
				subModuleSetup.getStatus() +" "+
				subModuleSetup.getOrderNo()+" "+
				subModuleSetup.getEmojiCode()+" "+
				subModuleSetup.getModuleSetup().getModuleId()+""
		);
		System.out.println("---------------------------------------------- ");
				
		
		subModuleSetup.setSubModuleId(subModuleSetupDto.getSubModuleId());
		subModuleSetup.setSubModuleNameEn(subModuleSetupDto.getSubModuleNameEn());
		subModuleSetup.setSubModuleNameAr(subModuleSetupDto.getSubModuleNameAr());
		subModuleSetup.setSubModuleCode(subModuleSetupDto.getSubModuleCode());
		subModuleSetup.setFontIcon(subModuleSetupDto.getFontIcon());
		subModuleSetup.setUrlLink(subModuleSetupDto.getUrlLink());
		subModuleSetup.setStatus(subModuleSetupDto.getStatus());
		subModuleSetup.setOrderNo(subModuleSetupDto.getOrderNo());
		subModuleSetup.setEmojiCode(subModuleSetupDto.getEmojiCode());
		
		ModuleSetup moduleSetup = ms_jpa_repo.findNonDeletedById(subModuleSetupDto.getModuleId()).orElseThrow(() -> new ResourceNotFoundException("MODULE with id: " + subModuleSetupDto.getModuleId() + " not found"));
		subModuleSetup.setModuleSetup(moduleSetup);
		
		
		SubModuleSetup updateSubModuleSetup = sub_jpa_repo.save(subModuleSetup);
				
		return modelMapper.map(updateSubModuleSetup, SubModuleSetupDto.class);
	}


	// HARD DELETION
	@Override
	public void delete_SubModuleSetup_ById(Long id) 
	{
		SubModuleSetup savedSubModuleSetup = sub_jpa_repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("SUB_MODULE with id: "+id+" not found in DB !!!"));
		sub_jpa_repo.delete(savedSubModuleSetup);
		
	}
	
	// SOFT DELETION
	@Override
	public void softDelete_SubModuleSetup_ById(
			Long subModuleId,
			Long deletedBy)
	{
		System.out.println(
				"SERVICE LAYER -> softDelete_SubModuleSetup_ById -> START");

		/*
		 * IMPORTANT:
		 *
		 * Use inherited findById(...)
		 * instead of findNonDeletedById(...).
		 *
		 * This allows us to determine whether:
		 * 1. Record does not exist
		 * 2. Record is already soft deleted
		 * 3. Record is available for soft deletion
		 */
		SubModuleSetup entity =
				sub_jpa_repo.findById(subModuleId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"SUB_MODULE with id: "
						+ subModuleId
						+ " not found in DB !!!"));

		if ("Y".equalsIgnoreCase(entity.getDeletedStatus()))
		{
			throw new IllegalArgumentException(
					"SUB_MODULE with id: "
					+ subModuleId
					+ " is already deleted.");
		}

		entity.setDeletedStatus("Y");
		entity.setDeletedBy(deletedBy);
		entity.setDeletionDateTimeStamp(LocalDateTime.now());
		entity.setUpdatedBy(deletedBy);

		sub_jpa_repo.save(entity);

		System.out.println("---------------------------------------------- ");
		System.out.println(
				"Service Layer -> SubModuleSetup -> SOFT DELETE -> PASS");
		System.out.println(entity);
		System.out.println("---------------------------------------------- ");

		System.out.println(
				"SERVICE LAYER -> softDelete_SubModuleSetup_ById -> END");
	}
	

	/* 	################################################################################################################################## */

											/* PAGINATION */

	
	@Override
	public Page<SubModuleSetupDto> get_SubModuleSetup_Page(
			String keyword,
			String status,
			int page,
			int size)
	{
		System.out.println(
				"SERVICE LAYER -> get_SubModuleSetup_Page -> START");

		/*
		 * -------------------------------------------------------------------------------------------------
		 * SAFE INPUT VALUES
		 * -------------------------------------------------------------------------------------------------
		 */

		String safeKeyword =
				keyword == null
				? ""
				: keyword.trim();

		String safeStatus =
				status == null
				? ""
				: status.trim().toUpperCase();


		/*
		 * -------------------------------------------------------------------------------------------------
		 * SAFE PAGINATION VALUES
		 * -------------------------------------------------------------------------------------------------
		 */

		int safePage =
				page < 0
				? 0
				: page;

		int safeSize =
				size < 1
				? 10
				: size;

		if(safeSize > 100)
		{
			safeSize = 100;
		}

		Pageable pageable =
				PageRequest.of(
						safePage,
						safeSize);


		/*
		 * -------------------------------------------------------------------------------------------------
		 * SELECT APPROPRIATE REPOSITORY METHOD
		 * -------------------------------------------------------------------------------------------------
		 */

		Page<SubModuleSetup> entityPage;


		/*
		 * CASE 1:
		 *
		 * No keyword
		 * No status
		 */
		if(
			safeKeyword.isEmpty()
			&& safeStatus.isEmpty()
		)
		{
			entityPage =
					sub_jpa_repo
					.findAllByOrderByOrderNoAscSubModuleIdAsc(
							pageable);
		}


		/*
		 * CASE 2:
		 *
		 * No keyword
		 * Status supplied
		 */
		else if(safeKeyword.isEmpty())
		{
			entityPage =
					sub_jpa_repo
					.findByStatusOrderByOrderNoAscSubModuleIdAsc(
							safeStatus,
							pageable);
		}


		/*
		 * CASE 3:
		 *
		 * Keyword supplied
		 * No status
		 */
		else if(safeStatus.isEmpty())
		{
			entityPage =
					sub_jpa_repo
					.searchByKeyword(
							safeKeyword,
							pageable);
		}


		/*
		 * CASE 4:
		 *
		 * Keyword supplied
		 * Status supplied
		 */
		else
		{
			entityPage =
					sub_jpa_repo
					.searchByStatusAndKeyword(
							safeStatus,
							safeKeyword,
							pageable);
		}


		/*
		 * -------------------------------------------------------------------------------------------------
		 * ENTITY PAGE -> DTO PAGE
		 * -------------------------------------------------------------------------------------------------
		 */

		Page<SubModuleSetupDto> dtoPage =
				entityPage.map(
						map_srv::mapToSubModuleSetupDto);


		System.out.println(
				"SERVICE LAYER -> get_SubModuleSetup_Page -> END");

		return dtoPage;
	}
	
	
	
}
```

### AppModuleServiceImpl.java

```java
package kw.kng.eclinic.service.core;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import kw.kng.eclinic.dto.core.AppModuleDto;
import kw.kng.eclinic.entity.core.AppModule;
import kw.kng.eclinic.entity.core.AppSetup;
import kw.kng.eclinic.entity.core.ModuleSetup;
import kw.kng.eclinic.repo.jpa.core.AppModuleRepo;
import kw.kng.eclinic.repo.jpa.core.AppSetupRepo;
import kw.kng.eclinic.repo.jpa.core.ModuleSetupRepo;
import kw.kng.prerequisites.exceptions.ResourceNotFoundException;

@Service
public class AppModuleServiceImpl implements AppModuleService 
{
	private AppModuleRepo am_jpa_repo;
	private AppSetupRepo as_jpa_repo;
	private ModuleSetupRepo ms_jpa_repo;

	private MapperService map_srv;

	public AppModuleServiceImpl(
	        AppModuleRepo am_jpa_repo,
	        AppSetupRepo as_jpa_repo,
	        ModuleSetupRepo ms_jpa_repo,
	        MapperService map_srv)
	{
	    this.am_jpa_repo = am_jpa_repo;
	    this.as_jpa_repo = as_jpa_repo;
	    this.ms_jpa_repo = ms_jpa_repo;
	    this.map_srv = map_srv;
	}

	@Override
	public List<AppModuleDto> get_AppModule_List_All()
	{
	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_All -> START");

	    List<AppModule> appModuleList =
	            am_jpa_repo.findAll();

	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_All -> END");

	    return appModuleList.stream()
	            .map(map_srv::mapToAppModuleDto)
	            .collect(Collectors.toList());
	}
	
	@Override
	public List<AppModuleDto> get_AppModule_List_Active()
	{
	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_Active -> START");

	    List<AppModule> appModuleList =
	            am_jpa_repo.findByStatus("Y");

	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_Active -> END");

	    return appModuleList.stream()
	            .map(map_srv::mapToAppModuleDto)
	            .collect(Collectors.toList());
	}
	
	@Override
	public List<AppModuleDto> get_AppModule_List_InActive()
	{
	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_InActive -> START");

	    List<AppModule> appModuleList =
	            am_jpa_repo.findByStatus("N");

	    System.out.println(
	            "SERVICE LAYER -> get_AppModule_List_InActive -> END");

	    return appModuleList.stream()
	            .map(map_srv::mapToAppModuleDto)
	            .collect(Collectors.toList());
	}
	
	// ############################################################################################################################
										// CRUD
	// ############################################################################################################################
	
	@Override
	public AppModuleDto create_AppModule(AppModuleDto appModuleDto)
	{
	    System.out.println(
	            "SERVICE LAYER -> Create APP_MODULE -> create_AppModule -> START");

	    /*
	     * Load parent AppSetup.
	     */
	    AppSetup app =
	            as_jpa_repo.findById(appModuleDto.getAppId())
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "APP with id: "
	                                    + appModuleDto.getAppId()
	                                    + " not found in DB !!!"));

	    /*
	     * Load parent ModuleSetup.
	     */
	    ModuleSetup module =
	            ms_jpa_repo.findById(appModuleDto.getModuleId())
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "MODULE with id: "
	                                    + appModuleDto.getModuleId()
	                                    + " not found in DB !!!"));

	    AppModule appModule = map_srv.mapToAppModuleEntity(appModuleDto, app, module);

	    System.out.println("---------------------------------------------- ");
	    System.out.println("Service Layer -> AppModule -> POST -> PASS -> "  + appModule);
	    System.out.println("---------------------------------------------- ");

	    AppModule savedAppModule =
	            am_jpa_repo.save(appModule);

	    return map_srv.mapToAppModuleDto(savedAppModule);
	}
	
	
	@Override
	public AppModuleDto get_AppModule_ById(Long id)
	{
	    AppModule appModule =
	            am_jpa_repo.findById(id)
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "APP_MODULE with id: "
	                                    + id
	                                    + " not found in DB !!!"));

	    System.out.println("---------------------------------------------- ");
	    System.out.println(
	            "Service Layer -> AppModule -> GET -> PASS -> "
	            + appModule);
	    System.out.println("---------------------------------------------- ");

	    return map_srv.mapToAppModuleDto(appModule);
	}
	
	
	@Override
	public AppModuleDto update_AppModule_ById(Long id, AppModuleDto appModuleDto)
	{
	    AppModule appModule =
	            am_jpa_repo.findById(id)
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "APP_MODULE with id: "
	                                    + id
	                                    + " not found in DB !!!"));

	    AppSetup app =
	            as_jpa_repo.findById(appModuleDto.getAppId())
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "APP with id: "
	                                    + appModuleDto.getAppId()
	                                    + " not found in DB !!!"));

	    ModuleSetup module =
	            ms_jpa_repo.findById(appModuleDto.getModuleId())
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "MODULE with id: "
	                                    + appModuleDto.getModuleId()
	                                    + " not found in DB !!!"));

	    map_srv.updateAppModuleEntity(
	            appModuleDto,
	            appModule,
	            app,
	            module);

	    System.out.println("---------------------------------------------- ");
	    System.out.println(
	            "Service Layer -> AppModule -> PUT -> PASS -> "
	            + appModule);
	    System.out.println("---------------------------------------------- ");

	    AppModule updatedAppModule =
	            am_jpa_repo.save(appModule);

	    return map_srv.mapToAppModuleDto(updatedAppModule);
	}
	
	@Override
	public void delete_AppModule_ById(Long id)
	{
	    AppModule appModule =
	            am_jpa_repo.findById(id)
	                    .orElseThrow(() ->
	                            new ResourceNotFoundException(
	                                    "APP_MODULE with id: "
	                                    + id
	                                    + " not found in DB !!!"));

	    System.out.println("---------------------------------------------- ");
	    System.out.println(
	            "Service Layer -> AppModule -> DELETE -> "
	            + appModule);
	    System.out.println("---------------------------------------------- ");

	    am_jpa_repo.delete(appModule);
	}
	
	
	
	
	
	
	
	
	
	// ############################################################################################################################
}
```

## 8. JDBC read models
Use Spring JDBC for HR views and hierarchy projections when entity persistence is unnecessary. Inspect the actual datasource and row mapping; do not assume JPA relationships apply to views. Bind parameters and return DTO projections.

### IEVwHrJdbcRepo.java

```java
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
public class IEVwHrJdbcRepo 
			 private NamedParameterJdbcTemplate namedParameterJdbcTemplate;
			 private RowMapper<IEVwHrDto> ie11_vw_hr_RowMapper() 
			     System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> ie11_vw_hr_RowMapper() -> START");
			         System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> ie11_vw_hr_RowMapper() -> END");
			 private RowMapper<IEVwUnitDto> ie11_vw_UNIT_RowMapper() 
			     System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> ie11_vw_UNIT_RowMapper() -> START");
			         System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> ie11_vw_UNIT_RowMapper() -> END");
			 public List<IEVwHrDto> get_IE11_VwHrDto_List_byMid(Long mid)
			    return namedParameterJdbcTemplate.query(sql, params, ie11_vw_hr_RowMapper()); 
			 public List<IEVwHrDto> get_IE11_VwHrDto_List_byName(String name)
			    return namedParameterJdbcTemplate.query(sql, params, ie11_vw_hr_RowMapper()); 
			 public List<String> get_IE11_VwHrDto_getDesignation()
					List<String> designations = namedParameterJdbcTemplate.queryForList(sql,new MapSqlParameterSource(), String.class);
			 public List<IEVwUnitDto> get_IE11_VwUnitDto_getUnit(String unitValue)
				 return namedParameterJdbcTemplate.query(sql, params, ie11_vw_UNIT_RowMapper());
```

### ItehsJdbcRepo.java

```java
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
public class ItehsJdbcRepo 
		 private NamedParameterJdbcTemplate namedParameterJdbcTemplate;
			 private RowMapper<ItehsVwHrDto> itehs_vw_hr_RowMapper() 
				 System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> itehs_vw_hr_RowMapper() -> START");
			         System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> itehs_vw_hr_RowMapper() -> END");
			 private RowMapper<AppHierarchyAssignDto> app_hie_ass_RowMapper()
				 System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> itehs_vw_hr_RowMapper() -> START");
			         System.out.println("REPO -> BOILER PLATE CODE RESOLVER -> itehs_vw_hr_RowMapper() -> END");
			 public List<ItehsVwHrDto> get_ItehsVwHrDto_List(Long mid)
			    return namedParameterJdbcTemplate.query(sql, params, itehs_vw_hr_RowMapper()); 
			 public ItehsVwHrDto get_itehs_vw_hr_mid_single(Long mid)
				 return namedParameterJdbcTemplate.queryForObject(sql, params, itehs_vw_hr_RowMapper()); 
			 public List<ItehsVwHrDto> get_ItehsVwHrDto_List_mid_nameEn(String value)
			    return namedParameterJdbcTemplate.query(sql, params, itehs_vw_hr_RowMapper()); 
			 public List<ItehsVwHrDto> get_ItehsVwHrDto_List_mid_nameAr(String value)
			    return namedParameterJdbcTemplate.query(sql, params, itehs_vw_hr_RowMapper()); 
			 public List<AppHierarchyAssignDto> get_AppHierarchy_module_Assign(List<Long> moduleId, String status)
				 return namedParameterJdbcTemplate.query(sql, params, app_hie_ass_RowMapper());
```

## 9. Swagger / OpenAPI
Use springdoc-openapi-ui 1.5.9 from the POM, not the commented Boot 3 starter. The separately uploaded BmeCampRest.java is the documentation reference: @Tag at class level groups endpoints, @Operation supplies summary and description, @ApiResponse documents HTTP outcomes. These annotations describe behavior; they do not enforce validation or authorization. Use @Valid @RequestBody with BindingResult immediately after the DTO, return 400 for invalid data, 201 for create and 200 for successful reads/updates/deletes as in the sample. Document additional 400/401/403/404/409 outcomes only when implemented. Verify `/v3/api-docs` and `/swagger-ui/index.html` under the actual context path and security configuration. Do not make sensitive APIs public just to expose Swagger.

```java
package kw.kng.bme.rest;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kw.kng.bme.dto.BmeCampDto;
import kw.kng.bme.service.BmeCampService;

@Tag(name = "BME Camp REST API", description = "BME Camp REST API - Create, Read, Update, Delete and Search operations")
@RestController
@RequestMapping("/bme_camp_rest")
public class BmeCampRest {
	private final BmeCampService bmeCampService;

	public BmeCampRest(BmeCampService bmeCampService) {
		this.bmeCampService = bmeCampService;
	}

	// ####################################################################################################################
	@Operation(summary = "Get All BME Camps REST API", description = "Fetches a list of all BME camp records")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@GetMapping("/all")
	public ResponseEntity<List<BmeCampDto>> get_BmeCamp_List_All() {
		return ResponseEntity.ok(bmeCampService.get_BmeCamp_List_All());
	}
	// ####################################################################################################################

	// ####################################################################################################################

	@Operation(summary = "Get Active BME Camps REST API", description = "Fetches a list of all active BME camp records")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@GetMapping("/active")
	public ResponseEntity<List<BmeCampDto>> get_BmeCamp_List_Active() {
		return ResponseEntity.ok(bmeCampService.get_BmeCamp_List_Active());
	}

	// ####################################################################################################################
	@Operation(summary = "Get Inactive BME Camps REST API", description = "Fetches a list of all inactive BME camp records")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@GetMapping("/inactive")
	public ResponseEntity<List<BmeCampDto>> get_BmeCamp_List_InActive() {
		return ResponseEntity.ok(bmeCampService.get_BmeCamp_List_InActive());
	}
	// ####################################################################################################################

	// ####################################################################################################################
	@Operation(summary = "Search BME Camps REST API", description = "Searches BME camp records using the provided keyword")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@GetMapping("/search")
	public ResponseEntity<List<BmeCampDto>> search_BmeCamp(
			@RequestParam(name = "keyword", required = false) String keyword) {
		return ResponseEntity.ok(bmeCampService.search_BmeCamp(keyword));
	}
	// ####################################################################################################################

	// ####################################################################################################################
	@Operation(summary = "Get BME Camp By Id REST API", description = "Fetches a single BME camp record by its camp id")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@GetMapping("/details/{campId}")
	public ResponseEntity<BmeCampDto> get_BmeCamp_ById(@PathVariable Long campId) {
		return ResponseEntity.ok(bmeCampService.get_BmeCamp_ById(campId));
	}
	// ####################################################################################################################

	// ####################################################################################################################
	@Operation(summary = "Create BME Camp REST API", description = "Saves a new BME camp record into the database")
	@ApiResponse(responseCode = "201", description = "HTTP Status 201 Created")
	@PostMapping("/create")
	public ResponseEntity<?> create_BmeCamp(@Valid @RequestBody BmeCampDto dto, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
		}

		try {
			return ResponseEntity.status(HttpStatus.CREATED).body(bmeCampService.create_BmeCamp(dto));
		} catch (IllegalArgumentException ex) {
			return ResponseEntity.badRequest().body(ex.getMessage());
		}
	}
	// ####################################################################################################################

	// ####################################################################################################################
	@Operation(summary = "Update BME Camp REST API", description = "Updates an existing BME camp record by id")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@PutMapping("/update/{campId}")
	public ResponseEntity<?> update_BmeCamp(@PathVariable Long campId, @Valid @RequestBody BmeCampDto dto,
			BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
		}

		try {
			dto.setCampId(campId);
			return ResponseEntity.ok(bmeCampService.update_BmeCamp_ById(campId, dto));
		} catch (IllegalArgumentException ex) {
			return ResponseEntity.badRequest().body(ex.getMessage());
		}
	}
	// ####################################################################################################################

	// ####################################################################################################################
	@Operation(summary = "Delete BME Camp REST API", description = "Permanently deletes a BME camp record by id")
	@ApiResponse(responseCode = "200", description = "HTTP Status 200 OK")
	@DeleteMapping("/delete/{campId}")
	public ResponseEntity<String> delete_BmeCamp(@PathVariable Long campId) {
		bmeCampService.delete_BmeCamp_ById(campId);
		return ResponseEntity.ok("BME camp deleted successfully.");
	}
	// ####################################################################################################################

}
```

## 10. Agent completion gate
- Confirm entity IDs, join columns, mappedBy, DTO fields, validation, sequence and audit rules against source.
- Generate repository, mapper interface/implementation, service interface/implementation and REST as a consistent set. Check every call signature.
- Add transactional boundaries for writes and lazy mapping where needed; avoid N+1 with targeted fetch plans. Never globally switch to EAGER.
- Test master, child and mapping CRUD, missing parent, duplicate association, mismatched parent, validation failure, page boundaries, combined search/status and soft-deleted exclusion.
- Check mapper update coverage against DTO: AppSetup update helper omits orderNo and displayStatus although frontend sends both. Resolve with developer rather than silently preserving this inconsistency.
- Review null overwrite, audit spoofing, entity logging, sensitive user fields, authorization and error handling. Do not reproduce sensitive logs.
- Run Maven tests/build under Java 8 with a safe test database; never execute destructive tests against production. Report changed files, test results and unresolved issues. This guide is static source analysis; no Maven build or live Oracle test was performed.
