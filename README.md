# windows-sys-kotlin in Kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Fwindows--sys--kotlin-blue.svg)](https://github.com/KotlinMania/windows-sys-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/windows-sys-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/windows-sys-kotlin)
[![Build status](https://img.shields.io/github/actions/workflow/status/KotlinMania/windows-sys-kotlin/ci.yml?branch=main)](https://github.com/KotlinMania/windows-sys-kotlin/actions)

This is a Kotlin Multiplatform line-by-line transliteration port of [`microsoft/windows-rs`](https://github.com/microsoft/windows-rs).

**Original Project:** This port is based on [`microsoft/windows-rs`](https://github.com/microsoft/windows-rs). All design credit and project intent belong to the upstream authors; this repository is a faithful port to Kotlin Multiplatform with no behavioural changes intended.

### Porting status

This is an **in-progress port**. The goal is feature parity with the upstream Rust crate while providing a native Kotlin Multiplatform API. Every Kotlin file carries a `// port-lint: source <path>` header naming its upstream Rust counterpart so the AST-distance tool can track provenance.

---

## About this Kotlin port

### Installation

```kotlin
dependencies {
    implementation("io.github.kotlinmania:windows-sys-kotlin:0.1.3")
}
```

### Kotlin/JS on Windows Node.js

The Maven JS KLIB contains Kotlin bindings, not the native Node addon.
Windows x64 Node.js 24 or newer needs the matching
`@kotlinmania/windowssys-native-bindings` npm package **as an explicit
dependency** in the Windows Node consumer. The npm package supplies a
prebuilt `.node` file; no compiler should be needed on the consumer.

Add the same released version of the npm package and the Maven module
in the consumer's `jsMain` dependencies:

```kotlin
implementation("io.github.kotlinmania:windows-sys-kotlin:<version>")
implementation(npm("@kotlinmania/windowssys-native-bindings", "<version>"))
```

Do not add this platform-specific npm dependency to a browser build.
A CI dry run produces an installable npm tarball, not a registry release.
Verify availability of the exact npm version before using it with a
Maven release.

### Seeking and reading on Windows

The Win32 filesystem package exposes `setFilePointerEx` and `readFile`.
Pass a byte offset as a Kotlin `Long` and check each call for a nonzero
return value. For synchronous reads, pass a null overlapped pointer and
inspect the bytes-read output: a successful call may return fewer bytes
than requested. See the [changelog](CHANGELOG.md).

### Building

```bash
./gradlew build
./gradlew test
```

### Targets

- Windows mingw-x64 (`mingwX64`)
- JVM (`jvm`, Windows JNI)
- JavaScript (`js`, browser + Node.js on Windows)

### Porting guidelines

See [AGENTS.md](AGENTS.md) and [CLAUDE.md](CLAUDE.md) for translator discipline, port-lint header convention, and Rust → Kotlin idiom mapping.

### License

This Kotlin port is distributed under the same MIT license as the upstream [`microsoft/windows-rs`](https://github.com/microsoft/windows-rs). See [LICENSE](LICENSE) (and any sibling `LICENSE-*` / `NOTICE` files mirrored from upstream) for the full text.

Original work copyrighted by the windows-rs authors.  
Kotlin port: Copyright (c) 2026 Sydney Renee and The Solace Project.

### Acknowledgments

Thanks to the [`microsoft/windows-rs`](https://github.com/microsoft/windows-rs) maintainers and contributors for the original Rust implementation. This port reproduces their work in Kotlin Multiplatform; bug reports about upstream design or behavior should go to the upstream repository.
