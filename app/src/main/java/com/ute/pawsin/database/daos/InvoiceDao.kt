package com.ute.pawsin.database.daos

import com.ute.pawsin.database.room.PawsInnRoomDatabase
import com.ute.pawsin.database.room.entities.InvoiceEntity
import java.text.SimpleDateFormat
import java.util.Locale

data class InvoiceRecord(
    val id: Long,
    val bookingId: String,
    val invoiceCode: String,
    val customerName: String,
    val petName: String,
    val roomCode: String,
    val billedDays: Int,
    val roomTotal: Long,
    val serviceTotal: Long,
    val discountAmount: Long,
    val grandTotal: Long,
    val paymentMethod: String,
    val issuedBy: String,
    val paidAt: String
)

class InvoiceDao(private val roomDb: PawsInnRoomDatabase) {

    private val dao get() = roomDb.invoiceDao()

    private fun InvoiceEntity.toRecord(): InvoiceRecord = InvoiceRecord(
        id = invoiceId,
        bookingId = bookingId,
        invoiceCode = invoiceCode,
        customerName = customerName,
        petName = petName,
        roomCode = roomCode,
        billedDays = billedDays,
        roomTotal = roomTotal,
        serviceTotal = serviceTotal,
        discountAmount = discountAmount,
        grandTotal = grandTotal,
        paymentMethod = paymentMethod,
        issuedBy = issuedBy,
        paidAt = paidAt
    )

    fun getAllInvoices(): List<InvoiceRecord> = dao.getAllInvoices().map { it.toRecord() }

    fun getInvoiceByBookingId(bookingId: String): InvoiceRecord? =
        dao.getInvoiceByBookingId(bookingId)?.toRecord()

    fun getTotalRevenue(): Long = dao.getTotalRevenue()
    fun getTotalRoomRevenue(): Long = dao.getTotalRoomRevenue()
    fun getTotalServiceRevenue(): Long = dao.getTotalServiceRevenue()

    fun createInvoice(
        bookingId: String,
        invoiceCode: String,
        customerName: String,
        petName: String,
        roomCode: String,
        billedDays: Int,
        roomTotal: Long,
        serviceTotal: Long,
        discountAmount: Long,
        grandTotal: Long,
        paymentMethod: String,
        issuedBy: String = "Hoàng Minh (NV01)"
    ): Long {
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
        return dao.insertInvoice(
            InvoiceEntity(
                bookingId = bookingId,
                invoiceCode = invoiceCode,
                customerName = customerName,
                petName = petName,
                roomCode = roomCode,
                billedDays = billedDays,
                roomTotal = roomTotal,
                serviceTotal = serviceTotal,
                discountAmount = discountAmount,
                grandTotal = grandTotal,
                paymentMethod = paymentMethod,
                issuedBy = issuedBy,
                paidAt = now
            )
        )
    }
}
