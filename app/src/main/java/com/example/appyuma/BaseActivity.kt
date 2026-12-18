package com.example.appyuma

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.appyuma.Home.HomeFragment
import com.example.appyuma.Message.MessageFragment
import com.example.appyuma.More.MoreFragment
import com.example.appyuma.PetaBelajar.PetaBelajarFragment
import com.example.appyuma.Progres.ProgresFragment
import com.example.appyuma.databinding.ActivityBaseBinding

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val imeVisible = ime.bottom > 0
            binding.bottomNavView.visibility = if (imeVisible) View.GONE else View.VISIBLE
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, if (imeVisible) ime.bottom else 0)
            insets
        }

        binding.bottomNavView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.peta -> {
                    replaceFragment(PetaBelajarFragment())
                    true
                }
                R.id.progres -> {
                    replaceFragment(ProgresFragment())
                    true
                }
                R.id.message -> {
                    replaceFragment(MessageFragment())
                    true
                }
                R.id.more -> {
                    replaceFragment(MoreFragment())
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            val startTab = intent.getIntExtra(EXTRA_START_TAB, R.id.home)
            if (startTab == R.id.home) {
                replaceFragment(HomeFragment())
            } else {
                binding.bottomNavView.selectedItemId = startTab
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tabId = intent.getIntExtra(EXTRA_START_TAB, -1)
        if (tabId != -1) {
            binding.bottomNavView.selectedItemId = tabId
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }

    companion object {
        const val EXTRA_START_TAB = "extra_start_tab"
    }
}
