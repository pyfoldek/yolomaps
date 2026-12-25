package app.organicmaps.yolo

import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.widget.Toast
import androidx.annotation.Keep
import androidx.annotation.XmlRes
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import app.organicmaps.R
import app.organicmaps.sdk.util.NetworkGuard
import app.organicmaps.settings.BaseXmlSettingsFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Screens of settings stored in the file of [YoloPrefs]. */
abstract class YoloSettingsFragment(@XmlRes private val xml: Int) :
    BaseXmlSettingsFragment(), SharedPreferences.OnSharedPreferenceChangeListener {
    override fun getXmlResources() = xml

    override fun onCreatePreferences(bundle: Bundle?, root: String?) {
        preferenceManager.sharedPreferencesName = YoloPrefs.FILE
        super.onCreatePreferences(bundle, root)
    }

    override fun onStart() {
        super.onStart()
        YoloPrefs.of(requireContext()).registerOnSharedPreferenceChangeListener(this)
    }

    override fun onStop() {
        YoloPrefs.of(requireContext()).unregisterOnSharedPreferenceChangeListener(this)
        super.onStop()
    }
}

@Keep
class YoloLookFragment : YoloSettingsFragment(R.xml.prefs_yolo_look) {
    override fun onCreatePreferences(bundle: Bundle?, root: String?) {
        super.onCreatePreferences(bundle, root)
        findPreference<Preference>("colors")!!.isVisible = YoloLook.canChangePalette
        findPreference<Preference>(YoloPrefs.MATERIAL)!!.isVisible = YoloLook.canChangePalette
        updateHue()
    }

    private fun updateHue() {
        findPreference<Preference>(YoloPrefs.CUSTOM_HUE)!!.isVisible =
            YoloPrefs.of(requireContext()).getInt(YoloPrefs.PALETTE, 0) == YoloPrefs.PALETTE_CUSTOM
    }

    override fun onSharedPreferenceChanged(prefs: SharedPreferences, key: String?) {
        updateHue()
        YoloLook.applyToApplication(requireContext().applicationContext)
        // Everything here changes the interface itself. The other screens do the same when the user returns to them.
        val activity = requireActivity()
        activity.window.decorView.post { activity.recreate() }
    }
}

@Keep
class YoloPrivacyFragment : YoloSettingsFragment(R.xml.prefs_yolo_privacy) {
    override fun onCreatePreferences(bundle: Bundle?, root: String?) {
        super.onCreatePreferences(bundle, root)
        findPreference<Preference>(YoloPrefs.LOCK)!!.setOnPreferenceChangeListener { _, value ->
            val possible = value == false || YoloPrivacy.canLock(requireContext())
            if (!possible)
                Toast.makeText(requireContext(), R.string.yolo_lock_impossible, Toast.LENGTH_LONG).show()
            possible
        }
        findPreference<EditTextPreference>(YoloPrefs.PROXY_ADDRESS)!!.apply {
            setOnBindEditTextListener {
                it.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
                it.hint = "127.0.0.1:1080"
            }
            setOnPreferenceChangeListener { _, value ->
                val valid = NetworkGuard.parseSocks(value as String) != null
                if (!valid)
                    Toast.makeText(requireContext(), R.string.yolo_proxy_invalid, Toast.LENGTH_LONG).show()
                valid
            }
        }
        findPreference<Preference>("wipe")!!.setOnPreferenceClickListener {
            MaterialAlertDialogBuilder(requireContext(), R.style.MwmTheme_AlertDialog)
                .setTitle(R.string.yolo_wipe_title)
                .setMessage(R.string.yolo_wipe_question)
                .setPositiveButton(R.string.delete) { _, _ ->
                    YoloPrivacy.wipe(requireContext())
                    Toast.makeText(requireContext(), R.string.yolo_wipe_done, Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            true
        }
        updateProxy()
    }

    private fun updateProxy() {
        findPreference<Preference>(YoloPrefs.PROXY_ADDRESS)!!.isVisible =
            YoloPrefs.of(requireContext()).getString(YoloPrefs.PROXY, "off") == "custom"
    }

    override fun onSharedPreferenceChanged(prefs: SharedPreferences, key: String?) {
        updateProxy()
        YoloPrivacy.applyNetwork(requireContext())
        YoloPrivacy.applySecureFlag(requireActivity())
    }
}
