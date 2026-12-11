# Team Registration Module Implementation Plan

Implement the "Módulo de Inscripción de Equipo" using Kotlin, Jetpack Compose, Room Database, and MVVM architecture within the existing Android project.

## User Review Required

> [!IMPORTANT]
> This module introduces **Kotlin**, **Jetpack Compose**, and **Room Database** to the project (which is currently Java/SQLiteOpenHelper). We will configure the necessary Gradle plugins and dependencies (Kotlin, KSP, Room, Compose BOM, and ViewModel Compose).

## Open Questions

- None. All requirements for enums, entities, DAO, Repository, ViewModel, and Jetpack Compose screen are specified.

## Proposed Changes

### Build Configuration & Dependencies
#### [MODIFY] [libs.versions.toml](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/gradle/libs.versions.toml)
- Add Kotlin, KSP, Room, Compose BOM, and Lifecycle ViewModel Compose versions and libraries.

#### [MODIFY] [build.gradle.kts (project)](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/build.gradle.kts)
- Apply Kotlin and KSP plugins.

#### [MODIFY] [build.gradle.kts (app)](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/build.gradle.kts)
- Enable Compose buildFeatures, add dependencies for Room, Compose, and Kotlin.

---

### Data Layer: Models & Enums (`com.club.deportivo.inscripcion.model`)
#### [NEW] [EstadoEquipo.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/EstadoEquipo.kt)
#### [NEW] [EstadoCampeonato.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/EstadoCampeonato.kt)
#### [NEW] [UsuarioEntity.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/UsuarioEntity.kt)
#### [NEW] [DelegadoEntity.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/DelegadoEntity.kt)
#### [NEW] [EquipoEntity.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/EquipoEntity.kt)
#### [NEW] [CampeonatoEntity.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/CampeonatoEntity.kt)
#### [NEW] [InscripcionEquipoEntity.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/InscripcionEquipoEntity.kt)
#### [NEW] [CampeonatoConEquipos.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/model/CampeonatoConEquipos.kt)

---

### Data Layer: Converters & Room Database (`com.club.deportivo.inscripcion.data`)
#### [NEW] [InscripcionTypeConverters.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/data/InscripcionTypeConverters.kt)
#### [NEW] [InscripcionDao.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/data/InscripcionDao.kt)
#### [NEW] [InscripcionDatabase.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/data/InscripcionDatabase.kt)
#### [NEW] [InscripcionRepository.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/data/InscripcionRepository.kt)

---

### Presentation Layer: ViewModel & Compose UI (`com.club.deportivo.inscripcion.ui`)
#### [NEW] [InscripcionEquipoViewModel.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/ui/InscripcionEquipoViewModel.kt)
#### [NEW] [InscripcionEquipoScreen.kt](file:///C:/Users/PC-208/AndroidStudioProjects/clubDeportivo/app/src/main/java/com/club/deportivo/inscripcion/ui/InscripcionEquipoScreen.kt)

## Verification Plan

### Automated Tests
- Gradle build verification (`app:assembleDebug`).

### Manual Verification
- Review Compose Preview or build successfully.
