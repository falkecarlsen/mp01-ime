package io.github.oin.titanpocketkeyboard

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager

/**
 * MP01: the keyboard's settings, kept in device-protected storage. The keyboard is direct-boot aware: it types the
 * passphrase on the lock screen after a reboot, before the first unlock, when normal (credential-protected) storage
 * is still locked and reading it throws IllegalStateException. The settings screen uses the same storage
 * (`PreferenceManager.setStorageDeviceProtected`).
 * Once unlocked, settings saved by versions before 1.0-mp01.12 are moved over (nothing happens when there are none).
 */
fun keyboardPreferences(context: Context): SharedPreferences {
	val storage = context.createDeviceProtectedStorageContext()
	val name = context.packageName + "_preferences" // the name androidx.preference uses for its default file
	if(context.getSystemService(UserManager::class.java).isUserUnlocked) {
		storage.moveSharedPreferencesFrom(context, name)
	}
	return storage.getSharedPreferences(name, Context.MODE_PRIVATE)
}
