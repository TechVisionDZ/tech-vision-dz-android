package com.techvisiondz.app.core

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression guard for the release-only startup crash in v1.2.17.
 *
 * Room instantiates generated database implementations reflectively, and with
 * `optimization { enable = true }` R8 removed
 * `androidx.work.impl.WorkDatabase_Impl.<init>()`. `androidx.startup`'s
 * WorkManager initializer then crashed the process at launch with
 * `NoSuchMethodException: androidx.work.impl.WorkDatabase_Impl.<init> []`.
 *
 * A release build is required to exercise R8, so this test pins the keep rule
 * that protects every generated Room database constructor.
 */
class R8KeepRulesTest {

    private fun keepRules(): String {
        val file = File("src/main/keepRules/rules.keep")
        assertTrue(
            "R8 keep rules must exist at ${file.absolutePath}",
            file.isFile,
        )
        return file.readText()
    }

    @Test
    fun roomDatabaseImplementationConstructorsAreKept() {
        val rule = Regex(
            """-keep\s+class\s+\*\s+extends\s+androidx\.room\.RoomDatabase\s*\{[^}]*<init>\(\);""",
        )
        assertTrue(
            "Every generated Room database (for example WorkManager's " +
                "androidx.work.impl.WorkDatabase_Impl) is created reflectively at app " +
                "startup, so its no-arg constructor must be kept from R8: " +
                "-keep class * extends androidx.room.RoomDatabase { <init>(); }",
            rule.containsMatchIn(keepRules()),
        )
    }
}
