
package com.a2511500030.mahasiswa

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.a2511500030.mahasiswa.api.ApiConfig
import com.a2511500030.mahasiswa.databinding.ActivityTambahMahasiswaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Toast.makeText(
            this,
            "FORM ACTIVITY TERBUKA",
            Toast.LENGTH_LONG
        ).show()

        supportActionBar?.title = "Tambah Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        // Validasi field kosong
        if (nama.isEmpty() || nim.isEmpty() || jurusanId.isEmpty()) {
            Toast.makeText(
                this,
                "Lengkapi nama, NIM, dan Jurusan ID",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Validasi panjang NIM
        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            return
        }

        // Validasi Jurusan ID
        if (jurusanId.toIntOrNull() == null) {
            binding.etJurusanId.error = "Jurusan ID harus berupa angka"
            return
        }

        // Tampilkan proses penyimpanan
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )

                val response = withContext( Dispatchers.IO) {
                    ApiConfig.getApiService().addMahasiswa(body)
                }

                if (response.isSuccessful && response.body()?.status == true) {

                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Data mahasiswa berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {
                    val code = response.code()
                    val message = response.body()?.message ?: response.message()

                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Gagal ($code): $message",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Koneksi timeout. Periksa server dan IP.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Gagal terhubung: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Terjadi kesalahan: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
