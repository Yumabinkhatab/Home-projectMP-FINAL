package com.example.appyuma

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appyuma.Message.tutorial.TutorialMessageActivity
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            delay(2000)

            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            val isLogin = OppiPrefs.isLoggedIn(this@SplashScreenActivity)
            val tutorialSeen = sharedPref.getBoolean("tutorial_seen", false)

            val target = when {
                isLogin && !OppiPrefs.isDiagnosticDone(this@SplashScreenActivity) -> DiagnosticActivity::class.java
                isLogin -> BaseActivity::class.java
                !tutorialSeen -> TutorialMessageActivity::class.java
                else -> LoginActivity::class.java
            }
            startActivity(Intent(this@SplashScreenActivity, target))
            finish()
        }
    }
}
