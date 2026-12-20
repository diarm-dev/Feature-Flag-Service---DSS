# Feature-Flag-Service---DSS
Projekti ne lenden Dizajni i Sistemit te Softuerit

Feature Flag Service eshte nje sherbim REST (Java / Spring Boot) per menaxhimin e feature flag-eve:
krijimi dhe cikli i jetes se flag-ut, vleresimi sipas rregullave te targetimit dhe historiku i
ndryshimeve me mundesi rollback-u.

## Arkitektura

Paketa baze eshte `com.ubt.featureflags`. Sistemi ndjek arkitekturen me shtresa te SAD-it:
`presentation` → `business` → `data`. Secili modul ka nga nje pakete ne secilen shtrese, ndersa
`common` permban punen e perbashket. Nje controller nuk perdor kurre nje repository direkt.

```
com/ubt/featureflags/
├── FeatureFlagServiceApplication.java
├── presentation/  flags/  evaluation/  audit/
├── business/      flags/  evaluation/  audit/
├── data/          flags/  evaluation/  audit/
└── common/        auth/   config/
```

## Tabela e pergjegjesive

| Anetari | Moduli | Paketat | Klasat kryesore | Design patterns | Pjesa e perbashket |
|---|---|---|---|---|---|
| Diar | Flag Lifecycle | `presentation.flags`, `business.flags`, `data.flags` | FlagController, EnvironmentController, FlagService, EnvironmentService, FeatureFlag, FlagState (DraftState, ActiveState, DisabledState, ArchivedState), FlagConfiguration, ConfigurationSnapshot, FlagChangeListener, FlagChangeEvent, entitetet dhe repository-t | State, Observer, Facade | `common.config` |
| Rinor | Targeting & Evaluation | `presentation.evaluation`, `business.evaluation`, `data.evaluation` | Controller-at e vleresimit, rregullave dhe segmenteve, EvaluationService, RuleService, TargetingRule (PercentageRule, SegmentRule), Segment, EvaluationContext, RuleFactory, entitetet dhe repository-t | Strategy, Factory | Skeleti (pom.xml, application.properties) |
| Amin | Audit & History | `presentation.audit`, `business.audit`, `data.audit` | AuditController, RollbackRequest, AuditEntryResponse, AuditService, AuditListener, AuditEntry, RollbackRejectedException, AuditRepository, SqlAuditRepository, AuditEntryEntity, AuditEntryRepository | Observer (AuditListener realizon FlagChangeListener), Facade (AuditService) | `common.auth`, README |

## Si lidhen modulet

| Kush therret | Metoda | Ku ndodhet |
|---|---|---|
| EvaluationService | `getFlag(flagKey)`, `getConfiguration(flagKey, envKey)` | FlagService |
| RuleService | `recordRuleChange(flagKey, envKey, oldValue, newValue, actor)` | FlagService |
| AuditService | `restoreConfiguration(flagKey, envKey, snapshot, actor)` | FlagService |
| FlagService | `onFlagChanged(event)` | AuditListener, permes FlagChangeListener |

## Nisja

```
mvn spring-boot:run
```

Aplikacioni nis ne `http://localhost:8080`; H2 console eshte ne `http://localhost:8080/h2-console`.

## Autentifikimi (`common.auth`)

- Perdoruesi administrator mbahet ne memorie: `admin` / `admin123` (HTTP Basic).
  Mund te ndryshohet me `featureflags.admin.username` dhe `featureflags.admin.password`.
- Kerkesat qe vetem lexojne (`GET`), p.sh. `GET /api/evaluate`, jane te hapura.
- Kerkesat qe ndryshojne te dhena (`POST`, `PUT`, `PATCH`, `DELETE`) kerkojne rolin `ADMIN`.

## API e modulit Flag Lifecycle

| Metoda | Endpoint | Pershkrimi |
|---|---|---|
| GET | `/flags` | Lista e te gjitha flag-eve |
| GET | `/flags/{key}` | Nje flag me variacionet |
| POST | `/flags` | Krijon flag ne gjendjen DRAFT; vetem `ADMIN` |
| POST | `/flags/{key}/variations` | Shton variacion; vetem `ADMIN` |
| POST | `/flags/{key}/activate` · `/disable` · `/archive` | Ndryshon gjendjen (modeli State); 409 kur kalimi nuk lejohet |
| GET / PUT | `/flags/{key}/configurations/{env}` | Lexon / ndryshon konfigurimin ne ambient |
| GET / POST | `/environments` | Lista / krijimi i ambienteve |

## API e modulit Targeting & Evaluation

| Metoda | Endpoint | Pershkrimi |
|---|---|---|
| GET | `/api/evaluate?flagKey=...&environment=...&userId=...` | Kthen variacionin per perdoruesin dhe arsyen (RULE_MATCH, DEFAULT, FLAG_OFF) |
| POST | `/flags/{key}/environments/{env}/rules` | Shton rregull targetimi; vetem `ADMIN` |
| PUT | `/flags/{key}/environments/{env}/rollout` | Ndryshon perqindjen e rollout-it; vetem `ADMIN` |
| POST | `/rules/{id}/activate` · `/rules/{id}/deactivate` | Aktivizon / çaktivizon rregullen |
| POST | `/segments` | Krijon segment perdoruesish |

## API e modulit Audit & History

| Metoda | Endpoint | Pershkrimi |
|---|---|---|
| GET | `/flags/{key}/history?environment={env}` | Historiku i flag-ut ne ambient, nga versioni me i ri te me i vjetri |
| POST | `/flags/{key}/rollback` | Trupi `{"environment": "production", "toVersion": 2}`; vetem `ADMIN`. Kthen 200 me regjistrimin `ROLLED_BACK`, 400 per parametra te gabuar, 404 kur versioni nuk ekziston, 409 kur flag-u eshte Archived |

## Demo

1. Nisni aplikacionin dhe hapni panelin e administrimit: `http://localhost:8080`.
2. Klikoni **Pergatit te dhenat e demos** (krijon ambientin `prod` dhe flag-et `new-inbox`, `dark-mode`, `promo-banner`).
3. Hapni `demo-klienti/index.html` me Live Server (p.sh. `http://127.0.0.1:5500/demo-klienti/index.html`).
   UBT Mail eshte nje aplikacion klient qe e pyet Feature Flag Service permes REST API çdo 2 sekonda.
4. Ne panel klikoni **Activate** / **Disable**: funksionet ne UBT Mail ndizen dhe fiken pa ndryshuar kodin e tij.

## Testimi

- Testet e njesise: `mvn test`
- Testet e API-se: importoni `postman/Feature-Flag-Service.postman_collection.json` ne Postman.

## Dokumentacioni

- `docs/Feature-Flag-Service-Dokumentacioni.docx` – modeli konceptual, SAD dhe DDD
- `docs/01-modeli-konceptual`, `docs/02-SAD`, `docs/03-DDD` – diagramet (draw.io dhe PNG)