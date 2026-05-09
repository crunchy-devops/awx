To build a plugin specifically for **Build #IU-261.23567.138**, you are targeting **IntelliJ IDEA 2026.1.1**.

You do **not** need to tell Devin (or any AI agent) to build the version from the GitHub JetBrains repository. Instead, you use the **IntelliJ Platform Gradle Plugin** to pull the pre-compiled binaries for that specific build.

### 1. Configuration in `build.gradle.kts`

You must specify the build version in your Gradle configuration. This tells the build system which SDK to download and compile against.

Using the modern **IntelliJ Platform Gradle Plugin (v2.x)**, your `build.gradle.kts` should look like this:

```kotlin
dependencies {
    intellijPlatform {
        // This targets your exact build version
        intellijIdea("2026.1.1") 
        
        // Or using the build number directly if 2026.1.1 doesn't resolve
        // intellijIdea("261.23567.138")
        
        instrumentationTools()
        pluginVerifier()
    }
}

```

### 2. Matching your `plugin.xml`

To ensure your plugin is actually installable on that version, you must set the compatibility range in your `src/main/resources/META-INF/plugin.xml`:

```xml
<idea-version since-build="261.23567" until-build="261.*" />

```

* **since-build="261.23567"**: Ensures it won't install on older 2026.1 EAP versions or 2025 releases.
* **until-build="261.*"**: Restricts it to the 2026.1 branch (recommended for stability).

---

### Should you use the GitHub Repo?

**No.** Building from the [intellij-community](https://github.com/JetBrains/intellij-community) GitHub repo is only for:

1. Contributing to the IDE itself.
2. Debugging deep internal IDE bugs.
3. Developing a plugin that requires unreleased, bleeding-edge internal APIs.

For standard plugin development, use the **IntelliJ Platform Artifacts** via Gradle. It is faster, handles dependencies automatically, and is the industry standard.

### Instructions for Devin

If you are asking Devin to set this up for you, give it these specific instructions:

1. "Use the **IntelliJ Platform Gradle Plugin v2.x**."
2. "Target **IntelliJ IDEA Ultimate 2026.1.1** (Build 261.23567.138)."
3. "Set the `since-build` in `plugin.xml` to `261.23567`."

**A quick heads-up:** Since you're on a very recent 2026 build, ensure Devin uses **Java 21 or 25** for the project SDK, as the 2026.x platform requires these newer runtimes.

---

## Build Issues & Solutions

### Issue 1: Missing Dependencies (OkHttp & Gson)

**Problem:** Build failed with compilation errors showing unresolved references to OkHttp classes like `Request`, `newCall`, `post`, `toRequestBody`, etc.

**Root Cause:** The `AwxApiClient.kt` file imported OkHttp and Gson classes but these dependencies were not declared in `build.gradle.kts`.

**Solution:** Added the missing dependencies to `build.gradle.kts`:
```kotlin
dependencies {
    // ... existing intellijPlatform configuration
    
    // Add missing dependencies
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
}
```

### Issue 2: Java Version Mismatch

**Problem:** Project was configured to use Java 17, but IntelliJ IDEA 2026.1.1 requires Java 21+.

**Root Cause:** 
- `kotlin { jvmToolchain(17) }` in build.gradle.kts
- `sourceCompatibility = "17"` and `targetCompatibility = "17"` 
- `org.gradle.java.home=/usr/lib/jvm/java-17-openjdk-amd64` in gradle.properties

**Solution:** Updated all Java version references from 17 to 21:

**build.gradle.kts:**
```kotlin
// Configure Java and Kotlin to use version 21
kotlin {
    jvmToolchain (21)
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
}
```

**gradle.properties:**
```properties
org.gradle.java.home=/usr/lib/jvm/java-21-openjdk-amd64
```

### Issue 3: Plugin ZIP File Not Created

**Problem:** Running `./gradlew build` completed successfully but no ZIP file was created.

**Root Cause:** The standard `build` task doesn't create the distributable plugin ZIP. The `buildPlugin` task is required.

**Solution:** Use the `buildPlugin` task:
```bash
./gradlew buildPlugin
```

### Issue 4: buildSearchableOptions Task Failure

**Problem:** `buildPlugin` task failed due to `buildSearchableOptions` task crashing with Java agent errors.

**Root Cause:** Coroutines debugging agent conflict during searchable options generation.

**Solution:** Exclude the problematic task and build directly:
```bash
./gradlew buildPlugin -x buildSearchableOptions
```

**Alternative:** Disable searchable options entirely in build.gradle.kts if the plugin doesn't provide custom settings:
```kotlin
intellijPlatform {
    buildSearchableOptions.set(false)
}
```

### Final Result

After applying all fixes:
- ✅ `./gradlew build` - Successful compilation
- ✅ `./gradlew buildPlugin -x buildSearchableOptions` - Creates distributable ZIP
- 📦 ZIP location: `build/distributions/awx-jetbrains-plugin-0.1.zip` (3.2MB)

### Complete Working Configuration

**build.gradle.kts (key sections):**
```kotlin
plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.3.0"
}

dependencies {
    intellijPlatform {
        intellijIdeaUltimate("2026.1.1")
        instrumentationTools()
        pluginVerifier()
    }
    
    // Critical dependencies
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
}

kotlin {
    jvmToolchain (21)
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
}
```

**gradle.properties:**
```properties
kotlin.stdlib.default.dependency=false
org.gradle.java.home=/usr/lib/jvm/java-21-openjdk-amd64
org.gradle.jvmargs=-Xmx2g -XX:MaxMetaspaceSize=512m
```