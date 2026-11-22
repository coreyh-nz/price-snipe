import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

// gives the precompiled script plugins the same type-safe `libs` accessor that normal build scripts get.
val Project.libs: LibrariesForLibs
    get() = the<LibrariesForLibs>()
