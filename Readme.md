# Android Utils

Collection of utilities for Android applications

## Motivation

This lib aims to provide some class utilities to help developing Android applications.

### Core

This lib provide utility class and methods

### Install

This lib provides all necessary classes to install app on Android. Application using this lib needs to share `android.uid.system`

## Requirements

- Android 10 (API 29) or later
- Java 8 bytecode: apps compiling with Java 8 or later can use the libraries
- Kotlin apps: Kotlin 1.9 or later (the libraries are compiled with Kotlin 2.0)

## Download

Libraries are published on the Coppernic Nexus, in `libs-release-coppernic`.

```groovy
repositories {
    // Coppernic Nexus repository that serves libs-release-coppernic
    maven { url "https://nexus.coppernic.fr/repository/libs-release-coppernic" }
}

dependencies {
    implementation 'com.github.Coppernic.AndroidUtils:core:<version>'
    implementation 'com.github.Coppernic.AndroidUtils:install:<version>'
    implementation 'com.github.Coppernic.AndroidUtils:net:<version>'
    implementation 'com.github.Coppernic.AndroidUtils:rx:<version>'
    implementation 'com.github.Coppernic.AndroidUtils:ui:<version>'
}
```

## Build

JDK 17 is required.

```bash
./gradlew assembleDebug testDebugUnitTest
# Publish the libraries to the local Maven repository
./gradlew :core:publishToMavenLocal :install:publishToMavenLocal :net:publishToMavenLocal :rx:publishToMavenLocal :ui:publishToMavenLocal
# Publish a release to the Coppernic Nexus, from the release tag
# (credentials: nexus_user / nexus_password in ~/.gradle/gradle.encrypted.properties, or -PnexusUser / -PnexusPassword)
VERSION=<tag> ./gradlew :core:publishReleasePublicationToNexusRepository :install:publishReleasePublicationToNexusRepository \
    :net:publishReleasePublicationToNexusRepository :rx:publishReleasePublicationToNexusRepository \
    :ui:publishReleasePublicationToNexusRepository
```

Dependency versions are in `gradle/libs.versions.toml`.

## Usage


## License

    Copyright (C) 2019 Coppernic

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.

