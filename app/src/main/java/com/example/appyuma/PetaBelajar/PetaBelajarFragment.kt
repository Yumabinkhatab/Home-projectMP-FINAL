package com.example.appyuma.PetaBelajar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.appyuma.DetailActivity
import com.example.appyuma.R
import com.example.appyuma.data.OppiData
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.TopicItem
import com.example.appyuma.databinding.FragmentPetaBelajarBinding
import com.google.android.material.card.MaterialCardView

class PetaBelajarFragment : Fragment() {

    private var _binding: FragmentPetaBelajarBinding? = null
    private val binding get() = _binding!!

    private var mapelAktif = "Matematika"
    private var topikAktif: List<TopicItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetaBelajarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Peta Belajar"
            subtitle = null
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(false)
        }

        val daftarKartu = listOf(
            binding.cvTopik1, binding.cvTopik2, binding.cvTopik3,
            binding.cvTopik4, binding.cvTopik5, binding.cvTopik6
        )

        binding.chipGroupMapel.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipMatematika -> tampilkanTopik("Matematika")
                R.id.chipLiterasi -> tampilkanTopik("Literasi")
                R.id.chipSains -> tampilkanTopik("Sains")
                R.id.chipUtbk -> tampilkanTopik("Persiapan UTBK")
            }
        }

        daftarKartu.forEachIndexed { index, kartu ->
            kartu.setOnClickListener {
                if (index >= topikAktif.size) return@setOnClickListener
                val topik = topikAktif[index]
                val status = OppiPrefs.getTopicStatus(requireContext(), mapelAktif, topik.title)
                if (status == "Terkunci") {
                    Toast.makeText(
                        requireContext(),
                        "${topik.title} masih terkunci, selesaikan kuis topik sebelumnya dulu ya!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val intent = DetailActivity.createIntent(
                        context = requireContext(),
                        title = topik.title,
                        subtitle = "$mapelAktif · Status: $status",
                        category = "$mapelAktif · $status",
                        description = topik.desc,
                        points = "Panduan Belajar Topik:\n" + topik.steps.joinToString("\n") { "• $it" },
                        isLesson = true,
                        subject = mapelAktif
                    )
                    startActivity(intent)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanTopik(mapelAktif)
    }

    private fun tampilkanTopik(namaMapel: String) {
        mapelAktif = namaMapel
        val daftarTopik = OppiData.topicsBySubject[namaMapel].orEmpty()
        topikAktif = daftarTopik

        val daftarKartu = listOf(
            binding.cvTopik1, binding.cvTopik2, binding.cvTopik3,
            binding.cvTopik4, binding.cvTopik5, binding.cvTopik6
        )
        val daftarIcon = listOf(
            binding.tvIcon1, binding.tvIcon2, binding.tvIcon3,
            binding.tvIcon4, binding.tvIcon5, binding.tvIcon6
        )
        val daftarJudul = listOf(
            binding.tvJudul1, binding.tvJudul2, binding.tvJudul3,
            binding.tvJudul4, binding.tvJudul5, binding.tvJudul6
        )
        val daftarStatus = listOf(
            binding.tvStatus1, binding.tvStatus2, binding.tvStatus3,
            binding.tvStatus4, binding.tvStatus5, binding.tvStatus6
        )

        var jumlahSelesai = 0
        for (i in daftarTopik.indices) {
            val topik = daftarTopik[i]
            val status = OppiPrefs.getTopicStatus(requireContext(), namaMapel, topik.title)
            val acc = OppiPrefs.getTopicAccuracy(requireContext(), topik.title)
            if (status == "Selesai") jumlahSelesai++

            daftarIcon[i].text = topik.icon
            daftarJudul[i].text = topik.title
            aturStatus(daftarKartu[i], daftarStatus[i], status, acc)
        }

        val xp = OppiPrefs.getXp(requireContext())
        binding.tvSummaryLabel.text = "Peta Belajar · $namaMapel · ⚡ $xp XP"
        binding.tvSummaryValue.text = "$jumlahSelesai dari ${daftarTopik.size} Topik Selesai"
        binding.pbSummary.progress =
            if (daftarTopik.isEmpty()) 0 else jumlahSelesai * 100 / daftarTopik.size
    }

    private fun aturStatus(kartu: MaterialCardView, tvStatus: TextView, status: String, acc: Int) {
        val context = requireContext()
        when (status) {
            "Selesai" -> {
                kartu.setCardBackgroundColor(ContextCompat.getColor(context, R.color.oppi_mint))
                tvStatus.text = if (acc >= 0) "✓ Selesai · $acc%" else "✓ Selesai"
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.oppi_green))
                kartu.alpha = 1f
            }
            "Sedang belajar" -> {
                kartu.setCardBackgroundColor(ContextCompat.getColor(context, R.color.oppi_lavender))
                tvStatus.text = "▶ Sedang belajar"
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.oppi_primary))
                kartu.alpha = 1f
            }
            else -> {
                kartu.setCardBackgroundColor(ContextCompat.getColor(context, R.color.oppi_card))
                tvStatus.text = "🔒 Terkunci"
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.oppi_gray))
                kartu.alpha = 0.6f
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
