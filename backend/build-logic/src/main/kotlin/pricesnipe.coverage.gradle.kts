import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins { id("pricesnipe.coverage-report") }

kover {
    reports {
        verify {
            rule("100% branch coverage") {
                bound {
                    minValue.set(100)
                    coverageUnits.set(CoverageUnit.BRANCH)
                }
            }
        }
    }
}

tasks.named("check") { dependsOn("koverVerify") }
