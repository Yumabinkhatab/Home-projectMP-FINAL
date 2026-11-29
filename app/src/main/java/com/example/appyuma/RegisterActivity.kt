package com.example.appyuma

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnRegister.setOnClickListener {
            val username = binding.etRegUsername.text.toString().trim()
            val password = binding.etRegPassword.text.toString()
            val confirm = binding.etRegConfirm.text.toString()
            val userClass = when (binding.chipGroupClass.checkedChipId) {
                R.id.chipKelas10 -> "Kelas 10 · SMA/SMK"
                R.id.chipKelas12 -> "Kelas 12 · Pejuang UTBK"
                else -> "Kelas 11 · Target UTBK"
            }

            when {
                username.isEmpty() -> showToast("Username tidak boleh kosong")
                password.length < 4 -> showToast("Password minimal 4 karakter")
                password != confirm -> showToast("Konfirmasi password tidak cocok")
                else -> {
                    OppiPrefs.registerUser(this, username, password, userClass)
                    val target = if (OppiPrefs.isDiagnosticDone(this)) {
                        BaseActivity::class.java
                    } else {
                        DiagnosticActivity::class.java
                    }
                    val intent = Intent(this, target)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
