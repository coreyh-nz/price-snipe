plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktfmt)
}

ktfmt {
    kotlinLangStyle()
    maxWidth.set(100)
}

dependencies {
    // puts the generated catalogue accessors (LibrariesForLibs) on the classpath of the precompiled
    // script plugins, so they can use `libs.foo.bar` just like regular build scripts.
    // see src/main/kotlin/LibsAccessor.kt.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.allopen.plugin)
    implementation(libs.kotlin.noarg.plugin)
    implementation(libs.ktfmt.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    implementation(libs.spring.boot.gradle.plugin)
}
