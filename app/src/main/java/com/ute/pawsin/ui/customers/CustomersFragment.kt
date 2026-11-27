package com.ute.pawsin.ui.customers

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
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ute.pawsin.CustomerDetailActivity
import com.ute.pawsin.R
import com.ute.pawsin.database.PawsInnRepository
import com.ute.pawsin.databinding.FragmentCustomersBinding
import com.ute.pawsin.model.Customer
import com.ute.pawsin.ui.adapters.CustomerAdapter

class CustomersFragment : Fragment() {

    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!

    private var currentList = mutableListOf<Customer>()
    private lateinit var adapter: CustomerAdapter
    private var selectedTierFilter: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CustomerAdapter(currentList) { customer ->
            val intent = Intent(requireContext(), CustomerDetailActivity::class.java).apply {
                putExtra("customer_id", customer.id)
            }
            startActivity(intent)
        }

        binding.rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCustomers.adapter = adapter

        setupFilterPills()
        applyFilters()

        binding.etCustomerSearch.doAfterTextChanged { applyFilters() }

        binding.fabAddCustomer.setOnClickListener {
            showAddCustomerDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        applyFilters()
    }

    private fun showAddCustomerDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(ctx).apply { hint = "Họ tên khách hàng *" }
        val etPhone = EditText(ctx).apply {
            hint = "Số điện thoại (10 số) *"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val etAddress = EditText(ctx).apply { hint = "Địa chỉ (VD: Quận 1, TP.HCM)" }
        val tiers = arrayOf("Mới", "Hội Viên Bạc", "VIP Vàng")
        val spTier = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, tiers)
        }
        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etAddress)
        layout.addView(spTier)

        AlertDialog.Builder(ctx)
            .setTitle("👤 Thêm khách hàng mới")
            .setView(layout)
            .setPositiveButton("Lưu vào SQLite") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val digits = phone.replace(Regex("[^0-9]"), "")
                if (name.length < 2) {
                    Toast.makeText(ctx, "⚠ Vui lòng nhập họ tên hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (digits.length < 9 || digits.length > 11) {
                    Toast.makeText(ctx, "⚠ Số điện thoại phải từ 9–11 chữ số!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val repo = PawsInnRepository.getInstance(ctx)
                val res = repo.customerDao.insertCustomer(
                    name = name,
                    phone = phone,
                    address = etAddress.text.toString(),
                    membershipTier = tiers[spTier.selectedItemPosition]
                )
                when {
                    res == -2L -> Toast.makeText(ctx, "⚠ Số điện thoại $phone đã tồn tại trong hệ thống!", Toast.LENGTH_LONG).show()
                    res > 0L -> {
                        Toast.makeText(ctx, "✔ Đã thêm khách hàng '$name' vào SQLite!", Toast.LENGTH_SHORT).show()
                        applyFilters()
                    }
                    else -> Toast.makeText(ctx, "❌ Không thể thêm khách hàng!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupFilterPills() {
        val pills = listOf(
            binding.filterCustAll to "ALL",
            binding.filterCustVip to "VIP",
            binding.filterCustSilver to "Bạc",
            binding.filterCustNew to "Mới"
        )

        fun highlightPill(active: TextView) {
            val ctx = requireContext()
            binding.filterCustAll.background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_white)
            binding.filterCustAll.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            binding.filterCustVip.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_gold_light)
            binding.filterCustVip.setTextColor(ContextCompat.getColor(ctx, R.color.accent_gold_dark))
            binding.filterCustSilver.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_blue_light)
            binding.filterCustSilver.setTextColor(ContextCompat.getColor(ctx, R.color.status_blue))
            binding.filterCustNew.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_green_light)
            binding.filterCustNew.setTextColor(ContextCompat.getColor(ctx, R.color.status_green_dark))

            active.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_orange)
            active.setTextColor(ContextCompat.getColor(ctx, R.color.white))
        }

        for ((pill, tierKey) in pills) {
            pill.setOnClickListener {
                selectedTierFilter = tierKey
                highlightPill(pill)
                applyFilters()
            }
        }
    }

    private fun applyFilters() {
        val repo = PawsInnRepository.getInstance(requireContext())
        val allCustomers = repo.customerDao.getAllCustomers()

        val vipCount = allCustomers.count { it.membershipTier.contains("VIP", true) }
        val silverCount = allCustomers.count { it.membershipTier.contains("Bạc", true) }
        val newCount = allCustomers.count { it.membershipTier.contains("Mới", true) }

        binding.tvCustomersCount.text = "${allCustomers.size} khách hàng thân thiết • Tích điểm thành viên"
        binding.filterCustAll.text = "Tất cả (${allCustomers.size})"
        binding.filterCustVip.text = "👑 VIP Vàng ($vipCount)"
        binding.filterCustSilver.text = "🥈 Bạc ($silverCount)"
        binding.filterCustNew.text = "🌱 Mới ($newCount)"

        val query = binding.etCustomerSearch.text?.toString()?.trim()?.lowercase() ?: ""
        val filtered = allCustomers.filter { cust ->
            val matchesQuery = query.isEmpty() ||
                cust.name.lowercase().contains(query) ||
                cust.phone.replace(" ", "").contains(query.replace(" ", "")) ||
                cust.petsList.any { it.lowercase().contains(query) }

            val matchesTier = selectedTierFilter == "ALL" ||
                cust.membershipTier.contains(selectedTierFilter, ignoreCase = true)

            matchesQuery && matchesTier
        }

        currentList.clear()
        currentList.addAll(filtered)
        if (::adapter.isInitialized) adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
