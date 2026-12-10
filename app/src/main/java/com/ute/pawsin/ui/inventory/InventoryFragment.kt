package com.ute.pawsin.ui.inventory

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.R
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentInventoryBinding
import com.ute.pawsin.model.InventoryItem
import com.ute.pawsin.ui.adapters.InventoryAdapter

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!
    private var selectedCategory: String = "ALL"
    private var displayedItems = mutableListOf<InventoryItem>()
    private lateinit var adapter: InventoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = InventoryAdapter(displayedItems) { item ->
            showAdjustStockDialog(item)
        }

        binding.rvInventory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInventory.adapter = adapter

        setupCategoryFilters()
        loadInventory()

        binding.etInventorySearch.doAfterTextChanged { loadInventory() }

        binding.btnScanBarcode.setOnClickListener {
            val repo = PawsInnRepository.getInstance(requireContext())
            val lowItem = repo.inventoryDao.getAllInventoryItems().firstOrNull { it.isWarning }
            if (lowItem != null) {
                showAdjustStockDialog(lowItem)
            } else {
                Toast.makeText(requireContext(), "📷 Tất cả mặt hàng đều đang đạt tồn kho an toàn!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.fabAddInventory.setOnClickListener {
            showAddInventoryDialog()
        }
    }

    private fun showAdjustStockDialog(item: InventoryItem) {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val modes = arrayOf("📥 Nhập kho (+)", "📤 Xuất kho (-)")
        val spMode = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, modes)
        }
        val etQty = EditText(ctx).apply {
            hint = "Số lượng (${item.unit})"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("5")
        }
        val etReason = EditText(ctx).apply {
            hint = "Lý do xuất/nhập (lưu vào bảng audit)"
            setText("Nhập hàng bổ sung định kỳ")
        }
        layout.addView(spMode)
        layout.addView(etQty)
        layout.addView(etReason)

        AlertDialog.Builder(ctx)
            .setTitle("📦 ${item.name} (Tồn: ${item.stock} ${item.unit})")
            .setView(layout)
            .setPositiveButton("Xác nhận") { _, _ ->
                val qty = etQty.text.toString().toIntOrNull()
                if (qty == null || qty <= 0) {
                    Toast.makeText(ctx, "⚠ Số lượng phải lớn hơn 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val isImport = spMode.selectedItemPosition == 0
                val delta = if (isImport) qty else -qty
                val empId = ctx.getSharedPreferences("pawsinn_prefs", Context.MODE_PRIVATE).getInt("employee_db_id", 1)
                val repo = PawsInnRepository.getInstance(ctx)
                val (ok, newStock) = repo.inventoryDao.adjustStockWithAudit(
                    itemId = item.id,
                    delta = delta,
                    reason = etReason.text.toString(),
                    employeeId = empId
                )
                if (ok) {
                    Toast.makeText(
                        ctx,
                        "✔ Đã ghi nhận giao dịch kho! Tồn mới của '${item.name}': $newStock ${item.unit}",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadInventory()
                } else {
                    Toast.makeText(ctx, "⚠ Không thể xuất vượt quá tồn kho hiện có (${item.stock} ${item.unit})!", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddInventoryDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(ctx).apply { hint = "Tên sản phẩm / vật tư *" }
        val cats = arrayOf("Thức ăn hạt", "Spa & Tắm", "Snack", "Vật tư")
        val spCat = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, cats)
        }
        val etSpec = EditText(ctx).apply { hint = "Quy cách (VD: Túi 2kg, Chai 500ml...)" }
        val etPrice = EditText(ctx).apply {
            hint = "Đơn giá (VNĐ)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("120000")
        }
        val etStock = EditText(ctx).apply {
            hint = "Tồn kho ban đầu *"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("10")
        }
        val etUnit = EditText(ctx).apply { hint = "Đơn vị (túi, chai, gói, bao...)"; setText("túi") }

        layout.addView(etName)
        layout.addView(spCat)
        layout.addView(etSpec)
        layout.addView(etPrice)
        layout.addView(etStock)
        layout.addView(etUnit)

        AlertDialog.Builder(ctx)
            .setTitle("➕ Thêm mặt hàng mới vào kho")
            .setView(layout)
            .setPositiveButton("Lưu SQLite") { _, _ ->
                val name = etName.text.toString().trim()
                val stock = etStock.text.toString().toIntOrNull()
                val price = etPrice.text.toString().toLongOrNull() ?: 0L
                if (name.isEmpty() || stock == null || stock < 0) {
                    Toast.makeText(ctx, "⚠ Vui lòng nhập tên sản phẩm và tồn kho >= 0!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val repo = PawsInnRepository.getInstance(ctx)
                repo.inventoryDao.insertInventoryItem(
                    name = name,
                    category = cats[spCat.selectedItemPosition],
                    spec = etSpec.text.toString().ifBlank { "Tiêu chuẩn" },
                    price = price,
                    stock = stock,
                    unit = etUnit.text.toString()
                )
                Toast.makeText(ctx, "✔ Đã thêm '$name' vào kho vật tư!", Toast.LENGTH_SHORT).show()
                loadInventory()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupCategoryFilters() {
        val pills = listOf(
            binding.filterInvAll to "ALL",
            binding.filterInvFood to "Thức ăn",
            binding.filterInvSpa to "Spa",
            binding.filterInvSnack to "Snack",
            binding.filterInvSupply to "Vật tư"
        )

        fun updateActivePill(active: TextView) {
            val ctx = requireContext()
            binding.filterInvAll.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
            binding.filterInvAll.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            binding.filterInvFood.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange_light)
            binding.filterInvFood.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
            binding.filterInvSpa.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
            binding.filterInvSpa.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue_dark))
            binding.filterInvSnack.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
            binding.filterInvSnack.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
            binding.filterInvSupply.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
            binding.filterInvSupply.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))

            active.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
            active.setTextColor(ContextCompat.getColor(ctx, R.color.white))
        }

        for ((pill, cat) in pills) {
            pill.setOnClickListener {
                selectedCategory = cat
                updateActivePill(pill)
                loadInventory()
            }
        }
    }

    private fun loadInventory() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val allItems = repo.inventoryDao.getAllInventoryItems()

        val lowCount = allItems.count { it.isWarning }
        val healthyCount = allItems.size - lowCount

        binding.tvInvTotalCount.text = "${allItems.size} loại"
        binding.tvInvLowStockCount.text = "$lowCount loại"
        binding.tvInvHealthyCount.text = "$healthyCount loại"

        val lowItem = allItems.firstOrNull { it.isWarning }
        if (lowItem != null) {
            binding.tvLowStockBannerText.text =
                "⚠ CẢNH BÁO TỒN KHO: ${lowItem.name} chỉ còn ${lowItem.stock} ${lowItem.unit}. Chạm để nhập/xuất!"
        } else {
            binding.tvLowStockBannerText.text =
                "✔ KHO VẬT TƯ AN TOÀN: Tất cả ${allItems.size} mặt hàng đều đạt định mức"
        }

        val query = binding.etInventorySearch.text?.toString()?.trim()?.lowercase() ?: ""
        val filtered = allItems.filter { item ->
            val matchCat = selectedCategory == "ALL" || item.category.contains(selectedCategory, ignoreCase = true)
            val matchQuery = query.isEmpty() ||
                item.name.lowercase().contains(query) ||
                item.spec.lowercase().contains(query) ||
                item.category.lowercase().contains(query)
            matchCat && matchQuery
        }

        displayedItems.clear()
        displayedItems.addAll(filtered)
        if (::adapter.isInitialized) adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
