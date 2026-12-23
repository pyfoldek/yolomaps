package app.organicmaps.yolo

import android.app.KeyguardManager
import android.os.Bundle
import android.widget.Button
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import app.organicmaps.R

/** Covers the app until the user confirms the screen lock of the phone (PIN, pattern, fingerprint). */
class LockActivity : AppCompatActivity() {
    private val confirm = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            YoloPrivacy.unlock()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        YoloLook.applyTo(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.yolo_lock)
        findViewById<Button>(R.id.unlock).setOnClickListener { ask() }
        onBackPressedDispatcher.addCallback(this) { finishAffinity() }
        if (savedInstanceState == null)
            ask()
    }

    override fun onResume() {
        super.onResume()
        // Another instance above this one has already been unlocked.
        if (!YoloPrivacy.isLocked)
            finish()
    }

    @Suppress("DEPRECATION")
    private fun ask() {
        val intent = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager)
            .createConfirmDeviceCredentialIntent(getString(app.organicmaps.branding.R.string.app_name), getString(R.string.yolo_lock_reason))
        if (intent != null) {
            confirm.launch(intent)
        } else {
            // The screen lock was removed from the phone, there is nothing left to ask for.
            YoloPrivacy.unlock()
            finish()
        }
    }
}
