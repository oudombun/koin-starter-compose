# Compose Koin Template

Single-module Android starter template using Kotlin, Jetpack Compose, and Koin.

## Included

- `Jetpack Compose` + Material 3
- `Jetpack Navigation 3` with type-safe `@Serializable` routes
- `Koin` 4 DI (`koin-android` + `koin-androidx-compose`)
- `Room DB` + typed `Jetpack DataStore` (Kotlinx Serialization)
- `Retrofit`, `OkHttp`, and `Kotlinx Serialization` converter
- `Coroutines` + `StateFlow` + `AppResult` helper
- Kotlin 2.2, KSP, Gradle Version Catalog, Target SDK 36

## Project Structure

```text
com.oudombun.starter/
├── core/
│   ├── common/
│   ├── network/
│   ├── database/
│   ├── datastore/
│   ├── data/
│   └── designsystem/
├── di/
├── navigation/
└── feature/
    ├── notes/
    └── detail/
```

## Updates

**2026**
- Upgraded to Compose BOM `2026.01.00`, Retrofit `2.11.0`, Room `2.8.5`, and Target SDK `36`
- Added `Jetpack Navigation 3` (`Notes` -> `Detail`) and typed `Jetpack DataStore`
- Replaced Gson with `Kotlinx Serialization` and upgraded Koin `viewModel` DSL
- Cleaned up legacy XML/Hilt version catalog entries, deprecated Gradle blocks, and template scaffolding

## License

Copyright 2026 Bun Monyoudom — licensed under the [Apache License 2.0](LICENSE).
