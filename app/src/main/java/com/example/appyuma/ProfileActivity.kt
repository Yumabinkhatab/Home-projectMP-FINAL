package com.example.appyuma

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ActivityProfileBinding
import com.example.appyuma.reminder.ReminderHelper
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var pendingTestNotif = false
    private var isUpdatingUi = false

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingTestNotif) {
                ReminderHelper.showNotification(this, isTest = true)
                Toast.makeText(this, "Notifikasi tes terkirim!", Toast.LENGTH_SHORT).show()
            } else {
                ReminderHelper.scheduleDaily(
                    this,
                    OppiPrefs.getReminderHour(this),
                    OppiPrefs.getReminderMinute(this)
                )
                Toast.makeText(this, "Pengingat harian diaktifkan!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Izin notifikasi belum diberikan", Toast.LENGTH_SHORT).show()
        }
        pendingTestNotif = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Profil & Pengaturan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun refreshUi() {
        val name = OppiPrefs.getUsername(this)
        val userClass = OppiPrefs.getUserClass(this)
        val level = OppiPrefs.getDiagnosticLevel(this)
        val xp = OppiPrefs.getXp(this)
        val streak = OppiPrefs.getStreak(this)
        val completed = OppiPrefs.getCompletedTopics(this).size

        binding.tvAvatarInitial.text = name.firstOrNull()?.uppercase() ?: "O"
        binding.tvProfileName.text = name
        binding.tvProfileClass.text = "$userClass · $level"
        binding.tvProfileStats.text = "⚡ $xp XP  ·  🔥 $streak Streak  ·  ✅ $completed Topik"

        isUpdatingUi = true
        binding.switchReminder.isChecked = OppiPrefs.isReminderEnabled(this)
        updateTimeLabel()

        binding.switchOfflineMode.isChecked = OppiPrefs.isOfflineMode(this)
        isUpdatingUi = false
        val saved = OppiPrefs.getSavedModules(this)
        binding.tvSavedModulesInfo.text = if (saved.isEmpty()) {
            "Belum ada modul disimpan offline. Simpan modul lewat tab Modul atau halaman Materi."
        } else {
            "Modul tersimpan offline (${saved.size}):\n• " + saved.joinToString("\n• ")
        }
    }

    private fun updateTimeLabel() {
        val h = OppiPrefs.getReminderHour(this)
        val m = OppiPrefs.getReminderMinute(this)
        binding.tvReminderTime.text = String.format(Locale.US, "Jam pengingat: %02d:%02d", h, m)
    }

    private fun setupListeners() {
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            OppiPrefs.setReminderEnabled(this, isChecked)
            if (isChecked) {
                if (hasNotifPermission()) {
                    ReminderHelper.scheduleDaily(
                        this,
                        OppiPrefs.getReminderHour(this),
                        OppiPrefs.getReminderMinute(this)
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pendingTestNotif = false
                    requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                ReminderHelper.cancelDaily(this)
            }
        }

        binding.btnPickTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    OppiPrefs.setReminderTime(this, hour, minute)
                    updateTimeLabel()
                    if (OppiPrefs.isReminderEnabled(this)) {
                        ReminderHelper.scheduleDaily(this, hour, minute)
                    }
                },
                OppiPrefs.getReminderHour(this),
                OppiPrefs.getReminderMinute(this),
                true
            ).show()
        }

        binding.btnTestNotif.setOnClickListener {
            if (hasNotifPermission()) {
                ReminderHelper.showNotification(this, isTest = true)
                Toast.makeText(this, "Notifikasi tes terkirim!", Toast.LENGTH_SHORT).show()
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pendingTestNotif = true
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        binding.switchOfflineMode.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            OppiPrefs.setOfflineMode(this, isChecked)
            val status = if (isChecked) "Mode Offline aktif (hemat kuota)" else "Mode Online aktif"
            Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
        }

        binding.btnRetakeDiagnostic.setOnClickListener {
            startActivity(Intent(this, DiagnosticActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    OppiPrefs.logout(this)
                    dialog.dismiss()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Tidak", null)
                .show()
        }
    }

    private fun hasNotifPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
