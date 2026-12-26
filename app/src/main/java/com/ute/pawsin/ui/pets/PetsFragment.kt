package com.ute.pawsin.ui.pets

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.PetPassportActivity
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentPetsBinding
import com.ute.pawsin.model.Pet
import com.ute.pawsin.ui.adapters.PetAdapter

class PetsFragment : Fragment() {

    private var _binding: FragmentPetsBinding? = null
    private val binding get() = _binding!!

    private var currentList = mutableListOf<Pet>()
    private var allPets: List<Pet> = emptyList()
    private lateinit var adapter: PetAdapter
    private var selectedFilterMode: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PetAdapter(currentList) { pet ->
            val intent = Intent(requireContext(), PetPassportActivity::class.java).apply {
                putExtra("pet_name", pet.name)
            }
            startActivity(intent)
        }

        binding.rvPets.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPets.adapter = adapter

        setupFilterCards()
        applyPetFilters()

        binding.etPetSearch.doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty()
            binding.btnClearPetSearch.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE
            applyPetFilters()
        }

        binding.btnClearPetSearch.setOnClickListener {
            binding.etPetSearch.text?.clear()
        }

        binding.btnBookByName.setOnClickListener {
            val currentQuery = binding.etPetSearch.text?.toString()?.trim().orEmpty()
            showQuickBookingDialog(currentQuery)
        }

        binding.fabAddPet.setOnClickListener {
            showAddPetDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        applyPetFilters()
    }

    private fun showAddPetDialog() {
        val ctx = requireContext()
        val repo = PawsInnRepository.getInstance(ctx)
        val customers = repo.customerDao.getAllCustomers()
        if (customers.isEmpty()) {
            Toast.makeText(ctx, "Vui lòng thêm khách hàng trước khi đăng ký thú cưng!", Toast.LENGTH_SHORT).show()
            return
        }

        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val custLabels = customers.map { "${it.name} (${it.phone})" }
        val spOwner = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, custLabels)
        }
        val etName = EditText(ctx).apply { hint = "Tên thú cưng *" }
        val speciesArr = arrayOf("Chó", "Mèo")
        val spSpecies = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, speciesArr)
        }
        val etBreed = EditText(ctx).apply { hint = "Giống (VD: Corgi, Mèo ALN, Poodle...)" }
        val etAge = EditText(ctx).apply { hint = "Tuổi (VD: 1.5 tuổi)"; setText("1 tuổi") }
        val etWeight = EditText(ctx).apply {
            hint = "Cân nặng (kg) *"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText("5.0")
        }
        val etAllergy = EditText(ctx).apply { hint = "Cảnh báo dị ứng (nếu có)" }
        val etDiet = EditText(ctx).apply { hint = "Chế độ ăn uống" }

        layout.addView(spOwner)
        layout.addView(etName)
        layout.addView(spSpecies)
        layout.addView(etBreed)
        layout.addView(etAge)
        layout.addView(etWeight)
        layout.addView(etAllergy)
        layout.addView(etDiet)

        AlertDialog.Builder(ctx)
            .setTitle("🐾 Đăng ký hồ sơ thú cưng mới")
            .setView(layout)
            .setPositiveButton("Lưu vào SQLite") { _, _ ->
                val name = etName.text.toString().trim()
                val weight = etWeight.text.toString().toDoubleOrNull()
                if (name.isEmpty()) {
                    Toast.makeText(ctx, "⚠ Vui lòng nhập tên thú cưng!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (weight == null || weight <= 0.0 || weight > 100.0) {
                    Toast.makeText(ctx, "⚠ Cân nặng phải từ 0.1 - 100 kg!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val owner = customers[spOwner.selectedItemPosition]
                repo.petDao.insertPet(
                    customerId = owner.id,
                    petName = name,
                    species = speciesArr[spSpecies.selectedItemPosition],
                    breed = etBreed.text.toString().ifBlank { "Thuần chủng" },
                    age = etAge.text.toString(),
                    weightKg = weight,
                    allergyWarning = etAllergy.text.toString(),
                    dietNotes = etDiet.text.toString()
                )
                Toast.makeText(ctx, "✔ Đã đăng ký bé '$name' cho ${owner.name}!", Toast.LENGTH_SHORT).show()
                applyPetFilters()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupFilterCards() {
        binding.filterPetAll.setOnClickListener {
            selectedFilterMode = "ALL"
            applyPetFilters()
        }
        binding.filterPetStaying.setOnClickListener {
            selectedFilterMode = "STAYING"
            applyPetFilters()
        }
        binding.filterPetHome.setOnClickListener {
            selectedFilterMode = "OUT"
            applyPetFilters()
        }
        binding.filterPetWarning.setOnClickListener {
            selectedFilterMode = "WARNING"
            applyPetFilters()
        }
    }

    private fun applyPetFilters() {
        val repo = PawsInnRepository.getInstance(requireContext())
        allPets = repo.petDao.getAllPets()
        val stayingCount = allPets.count { it.status.contains("Đang lưu trú", true) }
        binding.tvPetsHeaderCount.text = "${allPets.size} hồ sơ thú cưng • $stayingCount bé đang lưu trú"

        val query = binding.etPetSearch.text?.toString()?.trim()?.lowercase() ?: ""

        val filtered = allPets.filter { pet ->
            val matchesSearch = query.isEmpty() ||
                    pet.name.lowercase().contains(query) ||
                    pet.breed.lowercase().contains(query) ||
                    pet.customerName.lowercase().contains(query)

            val matchesCategory = when (selectedFilterMode) {
                "STAYING" -> pet.status.contains("Đang lưu trú", ignoreCase = true)
                "OUT" -> !pet.status.contains("Đang lưu trú", ignoreCase = true)
                "WARNING" -> !pet.allergyWarning.isNullOrEmpty()
                else -> true
            }

            matchesSearch && matchesCategory
        }

        currentList.clear()
        currentList.addAll(filtered)
        binding.tvEmptyPets.visibility = if (currentList.isEmpty()) View.VISIBLE else View.GONE
        if (::adapter.isInitialized) adapter.notifyDataSetChanged()
    }

    private fun showQuickBookingDialog(defaultPetName: String = "") {
        val ctx = requireContext()
        val repo = PawsInnRepository.getInstance(ctx)
        val latestPets = repo.petDao.getAllPets().ifEmpty { allPets }

        val input = EditText(ctx).apply {
            hint = "Nhập tên thú cưng cần đặt lưu trú"
            setText(defaultPetName)
        }

        AlertDialog.Builder(ctx)
            .setTitle("Đặt lưu trú theo tên")
            .setView(input)
            .setPositiveButton("Đặt lưu trú") { _, _ ->
                val petName = input.text.toString().trim()
                if (petName.isEmpty()) {
                    Toast.makeText(ctx, "Vui lòng nhập tên thú cưng", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val matched = latestPets.firstOrNull {
                    it.name.trim().equals(petName, ignoreCase = true)
                }
                if (matched == null) {
                    Toast.makeText(ctx, "Không tìm thấy hồ sơ thú cưng: $petName", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // TODO: gọi bookingDao.insert(...) với trạng thái mặc định "chờ xác nhận"
                Toast.makeText(
                    ctx,
                    "Đã tạo yêu cầu đặt lưu trú cho ${matched.name} (chờ xác nhận)",
                    Toast.LENGTH_SHORT
                ).show()
                applyPetFilters()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}