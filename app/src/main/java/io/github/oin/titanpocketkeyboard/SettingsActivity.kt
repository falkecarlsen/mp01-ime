package io.github.oin.titanpocketkeyboard

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SeekBarPreference

class SettingsActivity : AppCompatActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		keyboardPreferences(this) // moves settings from before 1.0-mp01.12 over, before the screen reads them
		setContentView(R.layout.settings_activity)
		if (savedInstanceState == null) {
			supportFragmentManager
				.beginTransaction()
				.replace(R.id.settings, SettingsFragment())
				.commit()
		}
		supportActionBar?.setDisplayHomeAsUpEnabled(true)
	}

	class SettingsFragment : PreferenceFragmentCompat() {
		override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
			preferenceManager.setStorageDeviceProtected() // where the keyboard reads them, see keyboardPreferences()
			setPreferencesFromResource(R.xml.preferences, rootKey)
			val context = activity
			if(context != null) {
				// MP01: the phone has no navigation bar and this keyboard draws nothing while typing, so Android's own
				// "switch keyboard" button never appears. These two entries are the way to change keyboards on the phone.
				findPreference<Preference>("SwitchKeyboard")?.onPreferenceClickListener = Preference.OnPreferenceClickListener {
					(context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
					true
				}
				findPreference<Preference>("ManageKeyboards")?.onPreferenceClickListener = Preference.OnPreferenceClickListener {
					startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
					true
				}
				updateActiveKeyboard()
				findPreference<Preference>("Reset")?.onPreferenceClickListener = Preference.OnPreferenceClickListener {
					AlertDialog.Builder(context)
						.setTitle("Reset settings")
						.setMessage("Do you really want to reset all the settings to their default value? This also forgets which emoji you use most.")
						.setIcon(android.R.drawable.ic_dialog_alert)
						.setPositiveButton(android.R.string.yes, DialogInterface.OnClickListener { dialog, which ->
							val editor = keyboardPreferences(context).edit()
							editor.clear()
							editor.commit()
							onCreatePreferences(savedInstanceState, rootKey) // re-inflate and re-attach the click listeners
						})
						.setNegativeButton(android.R.string.no, null)
						.show()
					true
				}
			}
		}

		/** Shows the active keyboard under "Switch keyboard"; refreshed when the picker dialog closes. */
		private fun updateActiveKeyboard() {
			val context = context ?: return
			val active = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
			val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
			val label = imm.enabledInputMethodList.firstOrNull { it.id == active }?.loadLabel(context.packageManager)
			findPreference<Preference>("SwitchKeyboard")?.summary =
				if(label != null) "Active: $label. Tap to choose another" else "Choose the active keyboard"
		}

		override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
			super.onViewCreated(view, savedInstanceState)
			view.viewTreeObserver.addOnWindowFocusChangeListener { hasFocus -> if(hasFocus) updateActiveKeyboard() }
		}

		override fun onResume() {
			super.onResume()
			updateActiveKeyboard()
		}
	}
}
