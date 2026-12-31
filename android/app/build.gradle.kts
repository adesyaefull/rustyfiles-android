plugins {
    id("com.android.application")
}

android {
    namespace = "com.gelenmedya.rustyfiles.android"
    compileSdk = 35
    ndkVersion = "29.0.14206865"

    val releaseStoreFile = System.getenv("RUSTYFILES_ANDROID_KEYSTORE")
    val releaseStorePassword = System.getenv("RUSTYFILES_ANDROID_STORE_PASSWORD")
    val releaseKeyAlias = System.getenv("RUSTYFILES_ANDROID_KEY_ALIAS")
    val releaseKeyPassword = System.getenv("RUSTYFILES_ANDROID_KEY_PASSWORD")
    val releaseSigningConfigured = listOf(
        releaseStoreFile,
        releaseStorePassword,
        releaseKeyAlias,
        releaseKeyPassword
    ).all { !it.isNullOrBlank() }

    defaultConfig {
        applicationId = "com.gelenmedya.rustyfiles.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(requireNotNull(releaseStoreFile))
                storePassword = requireNotNull(releaseStorePassword)
                keyAlias = requireNotNull(releaseKeyAlias)
                keyPassword = requireNotNull(releaseKeyPassword)
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
}

val repositoryRoot = rootProject.projectDir.parentFile
val ndkRoot = System.getenv("ANDROID_NDK_HOME")
    ?: System.getenv("ANDROID_NDK_ROOT")
    ?: android.ndkDirectory.absolutePath
val hostTag = when {
    System.getProperty("os.name").startsWith("Windows", ignoreCase = true) ->
        "windows-x86_64"
    System.getProperty("os.name").startsWith("Mac", ignoreCase = true) ->
        "darwin-x86_64"
    else -> "linux-x86_64"
}
val nativeToolExtension = if (hostTag.startsWith("windows")) ".cmd" else ""
val ndkBin = file("$ndkRoot/toolchains/llvm/prebuilt/$hostTag/bin")
val androidClang = file("$ndkBin/aarch64-linux-android26-clang$nativeToolExtension")
val llvmAr = file("$ndkBin/llvm-ar${if (hostTag.startsWith("windows")) ".exe" else ""}")
val rustTarget = "aarch64-linux-android"
val generatedRustLibraries = layout.buildDirectory.dir("generated/rustJniLibs")
val rustArchiveLibrary = file(
    "$repositoryRoot/target/$rustTarget/release/librf_archive_jni.so"
)

val buildRustArchiveBridge by tasks.registering(Exec::class) {
    workingDir = repositoryRoot
    commandLine(
        "cargo", "--config", "net.git-fetch-with-cli=false",
        "build", "--release", "--target", rustTarget,
        "--manifest-path", "android/native/rf-archive-jni/Cargo.toml"
    )
    environment("CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER", androidClang.absolutePath)
    environment("CC_aarch64_linux_android", androidClang.absolutePath)
    environment("AR_aarch64_linux_android", llvmAr.absolutePath)
    outputs.file(rustArchiveLibrary)
    doLast {
        val destination = generatedRustLibraries.get().file("arm64-v8a").asFile
        destination.mkdirs()
        rustArchiveLibrary.copyTo(
            destination.resolve("librf_archive_jni.so"),
            overwrite = true
        )
    }
}

android.sourceSets.getByName("main").jniLibs.srcDir(generatedRustLibraries)
tasks.named("preBuild").configure {
    dependsOn(buildRustArchiveBridge)
}
