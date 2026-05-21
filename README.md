![logo][logo]

Napier is a logger library for Kotlin Multiplatform.  
It supports Android, Darwin(iOS, macOS, watchOS, tvOS), JVM, JavaScript.  
Logs written in common module are displayed on logger viewer of each platform.

## Preview

### Android

format: `[Class name]$[Method name]: [Your log]`

uses the `android.util.Log`(Logcat)

![preview-android][preview-android]

### Darwin(iOS, macOS, watchOS, tvOS)[Intel/Apple silicon]

format: `[Date time][Symbol][Log level][Class name].[Method name] - [Your log]`

Added `[async]` label at the end, if it is called from suspend functions.

uses the `print`

![preview-ios][preview-ios]

### JavaScript

uses the `console.log`

![preview-js][preview-js]

### JVM

uses the `java.util.logging.Logger`

![preview-jvm][preview-jvm]

* common sample code

```kotlin
class Sample {

    fun hello(): String {
        Napier.v("Hello napier")
        Napier.d("optional tag", tag = "your tag")

        return "Hello Napier"
    }

    suspend fun suspendHello(): String {
        Napier.i("Hello")

        delay(3000L)

        Napier.w("Napier!")

        return "Suspend Hello Napier"
    }

    fun handleError() {
        try {
            throw Exception("throw error")
        } catch (e: Exception) {
            Napier.e("Napier Error", e)
        }
    }
}
```

## Download

### Repository

Available on Maven Central.

```kotlin
repositories {
    mavenCentral()
}
```

### Version

[![Maven Central](https://img.shields.io/maven-central/v/com.helloanwar/napier.svg)](https://central.sonatype.com/artifact/com.helloanwar/napier)

Latest version: **3.0.1**

### Version catalog (recommended)

Add to `gradle/libs.versions.toml`:

```toml
[versions]
napier = "3.0.1"

[libraries]
napier = { module = "com.helloanwar:napier", version.ref = "napier" }
```

### Common (KMP)

Add the dependency to your `commonMain` source set:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.napier)
        }
    }
}
```

Or without version catalog:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.helloanwar:napier:3.0.1")
        }
    }
}
```

### Android only

```kotlin
dependencies {
    implementation("com.helloanwar:napier:3.0.1")
}
```

## Usage

### Initialize

You must initialize Napier once per platform before logging.

#### Android

```kotlin
// In Application.onCreate()
Napier.base(DebugAntilog())
```

#### iOS

Write an initializer in your shared Kotlin module:

```kotlin
fun debugBuild() {
    Napier.base(DebugAntilog())
}
```

Call it from your Swift `AppDelegate`:

```swift
NapierProxyKt.debugBuild()
```

### Logging in common code

```kotlin
// verbose
Napier.v("Hello napier")
Napier.v { "Hello napier" }

// with a custom tag
Napier.d("optional tag", tag = "your tag")
Napier.d(tag = "your tag") { "optional tag" }

// with a throwable
try {
    ...
} catch (e: Exception) {
    Napier.e("Napier Error", e)
    Napier.e(e) { "Napier Error" }
}

// top-level function
log { "top-level" }
log(tag = "your tag") { "top-level" }
```

### Clear antilog

```kotlin
Napier.takeLogarithm()
```

## Log level

| Level   | Method       |
|:--------|:-------------|
| VERBOSE | Napier.v()   |
| DEBUG   | Napier.d()   |
| INFO    | Napier.i()   |
| WARNING | Napier.w()   |
| ERROR   | Napier.e()   |
| ASSERT  | Napier.wtf() |

## Advancement

You can inject a custom `Antilog` to change behavior between debug and release builds.

### Crashlytics

Write this in your `Application` class:

```kotlin
if (BuildConfig.DEBUG) {
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false)
    Napier.base(DebugAntilog())
} else {
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
    Napier.base(CrashlyticsAntilog(this))
}
```

Write this in your `AppDelegate`:

```swift
#if DEBUG
NapierProxyKt.debugBuild()
#else
FirebaseApp.configure()
NapierProxyKt.releaseBuild(antilog: CrashlyticsAntilog(
    crashlyticsAddLog: { priority, tag, message in
        Crashlytics.crashlytics().log("\(String(describing: tag)): \(String(describing: message))")
    },
    crashlyticsSendLog: { throwable in
        Crashlytics.crashlytics().record(error: throwable)
    }
))
#endif
```

## License

```
Copyright (C) 2019 A.Akira

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## Credit

This library is inspired by [Timber](https://github.com/JakeWharton/timber).

[logo]: arts/logo.jpg

[preview-android]: arts/screenshot-android.jpg

[preview-ios]: arts/screenshot-ios.jpg

[preview-js]: arts/screenshot-js.jpg

[preview-jvm]: arts/screenshot-jvm.jpg
