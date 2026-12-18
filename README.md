# sorso.

Tracker dell'acqua minimal per Android. Un tocco per aggiungere un bicchiere, l'acqua sale sullo schermo.

- Niente account, niente pubblicità, niente internet: i dati restano sul telefono (backup cloud di Android disattivato).
- Unico permesso: le notifiche, chiesto solo se attivi i promemoria.

## Tecnica

Kotlin, Jetpack Compose, Room. minSdk 26, compileSdk 37.2, JDK 17.

```
./gradlew assembleDebug        # APK di prova
./gradlew testDebugUnitTest    # include le catture della schermata in app/build/screenshots
```

Font: Bricolage Grotesque (SIL Open Font License, vedi `FONT-LICENSE-OFL.txt`).
