plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

ktlint {
    version.set(libs.versions.ktlint.asProvider())
}

dependencies {
    // puts the generated catalogue accessors (LibrariesForLibs) on the classpath of the precompiled script plugins,
    // so they can use `libs.foo.bar` just like regular build scripts. see src/main/kotlin/LibsAccessor.kt.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.allopen.plugin)
    implementation(libs.ktlint.gradle.plugin)
    implementation(libs.spring.boot.gradle.plugin)
}
