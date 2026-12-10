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

## API e modulit Audit & History

| Metoda | Endpoint | Pershkrimi |
|---|---|---|
| GET | `/flags/{key}/history?environment={env}` | Historiku i flag-ut ne ambient, nga versioni me i ri te me i vjetri |
| POST | `/flags/{key}/rollback` | Trupi `{"environment": "production", "toVersion": 2}`; vetem `ADMIN`. Kthen 200 me regjistrimin `ROLLED_BACK`, 400 per parametra te gabuar, 404 kur versioni nuk ekziston, 409 kur flag-u eshte Archived |
