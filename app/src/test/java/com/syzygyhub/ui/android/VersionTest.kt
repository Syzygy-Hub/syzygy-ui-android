package com.syzygyhub.ui.android

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class VersionTest {
    @Test
    fun `manifest and build file both say 3_5_7`() {
        assertTrue("\nversion: 3.5.7\n" in File("../syzygy.yml").readText())
        assertTrue("val syzygyVersion = \"3.5.7\"" in File("build.gradle.kts").readText())
    }
}
