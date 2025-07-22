# Multi Platform Evolve

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT) [![pipeline status](https://gitlab.com/kotlin-multiplatform-mobile/evolve/badges/main/pipeline.svg)](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/commits/main) [![coverage report](https://gitlab.com/kotlin-multiplatform-mobile/evolve/badges/main/coverage.svg)](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/commits/main) [![Latest Release](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/badges/release.svg)](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/releases)


## Contents

- [Hackathon Challenge](#hackathon-challenge-evolve-pokémon-performance-investigation)
- [Features](#features)
- [Demo](#demo)
- [Requirements](#requirements)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Commands](#commands)

## Hackathon Challenge: Evolve Pokémon Performance Investigation

Welcome to the **Evolve Pokémon** development challenge.

You’ve received a functional build of a Evolve Pokémon App. Users can view detailed stats, interact with images, and feed berries through a drag-and-drop interface. However, during internal testing, several subtle issues have been observed across different devices and usage scenarios.

Your task is to **investigate, identify, and resolve** the performance problems hidden within the current implementation.

---

### What to Expect

While the app appears to work correctly at first glance, testers have reported:

- Freezing or temporary unresponsiveness during certain actions  
- Crashes after extended use, particularly when scrolling through large lists  
- Noticeable lag or stutter during drag-and-drop interactions  
- Unexpected app terminations on slower devices

---

### Your Objective

Explore the implementation and:

- Improve the responsiveness and overall user experience  
- Optimize memory usage to ensure stability  
- Ensure smooth and consistent drag-and-drop interactions  
- Maintain all existing functionality

Pay special attention to how images are handled, how background work is scheduled, and how user interactions are processed on the main thread.

---

### Deliverables

- A fully working and optimized version of the Pokémon Detail Screen  
- *(Optional)* A brief explanation of the issues you discovered and how you addressed them

---

This challenge is designed to test your ability to analyze unfamiliar code, identify hidden bottlenecks, and deliver a polished, performant user experience.

## Features

- Provide onboarding story with 2 mode
    - Single to evolve 1 pokemon
    - Multiple to evolve multiple pokemon
- Provide explore pokemon screen with search autocomplete by name
- Provide see detail pokemon with animation
- Provide list saved collections pokemon
- Provide detail of pokemon:
    - Drag and drop berry to feed pokemon
    - Animated progress to evolve
    - Shining animation after progress fully achieved
    - Evolve pokemon
    - Delete pokemon with dialog confirmation
- Enriched with sound effects and vibrate gesture
- Powered by KMM with KOIN for dependency injection and using MVVM pattern with clean architecture.

## Demo

### Android

![Demo Single Evolve](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/demo_android_single.gif){width=250px}
![Demo Multiple Evolve](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/demo_android_multiple.gif){width=250px}

To install this example app on Android, you can join as Tester on this [Firebase Distribution Invitation Link](https://appdistribution.firebase.dev/i/dc55d903fc28931b).
Or build on your local with follow the project [Requirements](#requirements)

### IOS

![Demo Single Evolve](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/demo_ios_single.gif){width=250px}
![Demo Multiple Evolve](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/demo_ios_multiple.gif){width=250px}

## Requirements

1. Minimum Android/SDK Version: 24
2. Deployment Target iOS/SDK Version: 14.1
3. Target Android/SDK Version: 35
4. Compile Android/SDK Version: 35
5. This project is built using Android Studio version 2024.2.2 and Android Gradle 8.9
6. For iOS, please install [COCOAPODS](https://cocoapods.org/)
7. Update local.properties in your root folder, add this content:
```
flavors=store                       # coma separated
mainFlavor=store
host_store=pokeapi.co            # format: host_<flavor>
api_store=https\://pokeapi.co     # format: api_<flavor>
# add more host and api for other flavors
```

## Project Structure

```plantuml
:evolve_shared;
fork
    :example_android;
fork again
    :evolve_ios;
    :example_ios;
end fork
end
```

For the high level hierarchy, the project separate into 4 main modules, which are :

### 1. [Example Android](https://gitlab.com/kotlin-multiplatform-mobile/evolve/tree/main/example_android)

This module contains the android application's example usage of this project.

### 2. [Example iOS](https://gitlab.com/kotlin-multiplatform-mobile/evolve/tree/main/example_ios)

This module contains the iOS application's example usage of this project.

### 3. [Evolve iOS](https://gitlab.com/kotlin-multiplatform-mobile/evolve/tree/main/evolve_ios)
This module contains iOS code that holds the iOS library, that can be injected to iOS app.

### 4. [Evolve Shared](https://gitlab.com/kotlin-multiplatform-mobile/evolve/tree/main/evolve_shared)
This module contains shared code that holds the domain and data layers and some part of the presentation logic ie.shared viewmodels.

## Architecture

This project implement
Clean [Architecture by Fernando Cejas](https://github.com/android10/Android-CleanArchitecture)

### Clean architecture

![Image Clean architecture](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/clean_architecture.png)

### Architectural approach

![Image Architectural approach](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/clean_architecture_layers.png)

### Architectural reactive approach

![Image Architectural reactive approach](https://gitlab.com/kotlin-multiplatform-mobile/evolve/-/raw/main/resources/clean_architecture_layers_details.png)

## Commands

Here are some useful gradle/adb commands for executing this example:

* ./gradlew clean build - Build the entire project and execute unit tests
* ./gradlew clean sonarqube - Execute sonarqube coverage report
* ./gradlew assembleStoreDebug dokkaGfm - Generate documentation
* ./gradlew lintStoreDebug - Run linter
* ./gradlew test{flavor}{buildType}UnitTest - Execute unit tests e.g., testStoreDebugUnitTest
* ./gradlew testStoreDebugUnitTest koverXmlReport - Generate coverage report
* ./gradlew assemble{flavor}{buildType} - Create apk/aar file e.g., assembleStoreDebug
* ./gradlew :evolve_shared:assembleXCFramework - Generate XCFramework for iOS
* ./gradlew assembleStoreDebug publish - Publish - Publish to repository packages (MAVEN)
* ./gradlew publish - Publish - Publish to repository packages (MAVEN)