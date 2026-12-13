package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.InventoryItemEntity
import com.ute.pawsin.database.room.entities.InventoryTransactionEntity
import com.ute.pawsin.model.InventoryItem
import java.text.SimpleDateFormat
import java.util.Locale

class InventoryDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.inventoryDao()

    private fun InventoryItemEntity.toModel(): InventoryItem = InventoryItem(
        id = itemId,
        name = itemName,
        category = category,
        spec = spec ?: "",
        price = price,
        stock = stock,
        unit = unit,
        isWarning = isWarning == 1,
        warningText = warningText,
        minThreshold = minThreshold
    )

    fun getAllInventoryItems(): List<InventoryItem> =
        dao.getAllInventoryItems().map { it.toModel() }

    fun adjustStockWithAudit(
        itemId: Int,
        delta: Int,
        reason: String,
        employeeId: Int = 1
    ): Pair<Boolean, Int> {
        val current = dao.getInventoryItemById(itemId) ?: return Pair(false, 0)
        val newStock = current.stock + delta
        if (newStock < 0) return Pair(false, current.stock)

        val isWarn = newStock <= current.minThreshold
        val warnText = if (isWarn) {
            "CẢNH BÁO NHẬP HÀNG! Tồn kho nguy cấp $newStock ${current.unit}"
        } else null

        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(System.currentTimeMillis())

        roomDb.runInTransaction {
            dao.updateInventoryStock(
                itemId = itemId,
                stock = newStock,
                isWarning = if (isWarn) 1 else 0,
                warningText = warnText
            )
            dao.insertInventoryTransaction(
                InventoryTransactionEntity(
                    itemId = itemId,
                    employeeId = employeeId,
                    transactionType = if (delta >= 0) "IMPORT" else "EXPORT",
                    quantity = kotlin.math.abs(delta),
                    reason = reason.ifBlank { if (delta >= 0) "Nhập kho bổ sung" else "Xuất sử dụng nội bộ" },
                    recordedAt = now
                )
            )
        }
        return Pair(true, newStock)
    }

    fun insertInventoryItem(
        name: String,
        category: String,
        spec: String,
        price: Long,
        stock: Int,
        unit: String,
        minThreshold: Int = 5
    ): Long {
        val isWarn = stock <= minThreshold
        val safeUnit = unit.trim().ifEmpty { "cái" }
        return dao.insertInventoryItem(
            InventoryItemEntity(
                itemName = name.trim(),
                category = category,
                spec = spec.trim(),
                price = price,
                stock = stock,
                unit = safeUnit,
                minThreshold = minThreshold,
                isWarning = if (isWarn) 1 else 0,
                warningText = if (isWarn) "⚠ Tồn kho thấp ($stock $safeUnit)" else null
            )
        )
    }

    fun updateStock(itemId: Int, newStock: Int): Boolean {
        val current = dao.getInventoryItemById(itemId) ?: return false
        return adjustStockWithAudit(itemId, newStock - current.stock, "Cập nhật tồn kho").first
    }
}
