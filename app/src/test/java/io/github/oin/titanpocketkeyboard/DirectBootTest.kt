package io.github.oin.titanpocketkeyboard

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Fix: the keyboard runs on the lock screen before the first unlock (direct boot), when normal storage is locked and
 * reading settings from it crashes. All settings must go through keyboardPreferences() (device-protected storage).
 * A source check, because direct boot can't be simulated in a JVM test. Runs in the app/ module folder.
 */
class DirectBootTest {
	private val sources = File("src/main/java").walk().filter { it.extension == "kt" }.associate { it.name to it.readText() }

	@Test fun keyboardIsDirectBootAware() =
		assertTrue(File("src/main/AndroidManifest.xml").readText().contains("android:directBootAware=\"true\""))

	@Test fun noSettingsReadFromNormalStorage() {
		for((name, text) in sources) {
			assertTrue("$name reads default preferences directly; use keyboardPreferences()", "getDefaultSharedPreferences" !in text)
		}
		assertTrue(sources.getValue("Preferences.kt").contains("createDeviceProtectedStorageContext()"))
	}

	@Test fun settingsScreenUsesTheSameStorage() =
		assertTrue(sources.getValue("SettingsActivity.kt").contains("preferenceManager.setStorageDeviceProtected()"))
}
