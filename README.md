# Lotto Tracker

En Android-app til at holde styr på, hvad man bruger på lotto — og hvad man får igen.

Appen registrerer hvert køb og dets resultat og regner ud, hvor stor en del af pengene
der kommer tilbage. Alt ligger lokalt på telefonen: ingen konto, ingen server, ingen
data der sendes nogen steder hen.

## Funktioner

**Tre typer køb**, som hver især opfører sig forskelligt, fordi resultatet kendes på
forskellige tidspunkter:

| Type | Resultat | Sådan registreres det |
|------|----------|------------------------|
| Lotto | Kommer efter trækningen | Købet står som "Afventer", indtil resultatet tastes ind |
| Lotteri | Uafhængigt af betalingen | Betalinger og gevinster registreres hver for sig |
| Skrabelod | Kendes med det samme | Pris og gevinst tastes ind på én gang |

**Statistik** — nettoresultat og retur i procent, opgjort pr. type, pr. spil, pr. klub
og pr. måned, med søjlediagram og årsvælger.

**Klubber** — spiller man sammen med andre, kan hvert køb knyttes til en klub, så man
kan se hvilken der giver mest tilbage. Man registrerer kun sin egen andel. Spiller man
alene, lader man feltet stå tomt.

**Tilpasning** — spil, lotterier, skrabelodder og klubber oprettes, omdøbes og fjernes
af brugeren selv. Bruger man ikke klubber, lotterier eller skrabelodder, kan de slås
fra, uden at data går tabt.

**Backup** — data kan eksporteres til og importeres fra en JSON-fil. Appen skriver
desuden løbende en automatisk sikkerhedskopi lokalt.

## Teknik

Kotlin, Jetpack Compose (Material 3) og Room. minSdk 26, compileSdk 35.

## Byg

```
./gradlew assembleDebug
```

Kræver en `local.properties` med stien til Android SDK'et:

```
sdk.dir=/sti/til/Android/Sdk
```
