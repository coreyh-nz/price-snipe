import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

// gives precompiled script plugins the same type-safe `libs` accessor that build scripts get.
val Project.libs: LibrariesForLibs
    get() = the<LibrariesForLibs>()
