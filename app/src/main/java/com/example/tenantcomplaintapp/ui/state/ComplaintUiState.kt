package com.example.tenantcomplaintapp.ui.state

import com.example.tenantcomplaintapp.data.Complaint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class UserRole(val label: String) {
    TENANT("Penghuni"),
    OWNER("Pemilik Kos")
}

object ComplaintStatus {
    const val PENDING = "Belum Dikerjakan"
    const val IN_PROGRESS = "Sedang Dikerjakan"
    const val DONE = "Sudah Selesai"

    val all = listOf(PENDING, IN_PROGRESS, DONE)
}

object ComplaintOptions {
    val kostList = listOf("Kost Utama")
    val categories = listOf("Listrik", "Air & Plumbing", "Kebersihan", "Wi-Fi", "Keamanan", "Lainnya")
    val priorities = listOf("Rendah", "Sedang", "Tinggi")
    val floors = listOf("Lantai 1", "Lantai 2", "Lantai 3", "Lantai 4", "Fasilitas Umum")

    val technicians = listOf(
        "Pak Budi (Teknisi Listrik & AC)",
        "Pak Joko (Teknisi Air & Perpipaan)",
        "Mas Agus (Teknisi Wi-Fi & Jaringan)",
        "Pak Slamet (Serba Bisa / Maintenance)"
    )

    val etaOptions = listOf(5, 10, 15, 20, 30, 45, 60)

    val roomsByFloor = mapOf(
        "Lantai 1" to listOf("Kamar 101", "Kamar 102", "Kamar 103", "Kamar 104", "Kamar 105"),
        "Lantai 2" to listOf("Kamar 201", "Kamar 202", "Kamar 203", "Kamar 204", "Kamar 205"),
        "Lantai 3" to listOf("Kamar 301", "Kamar 302", "Kamar 303", "Kamar 304", "Kamar 305"),
        "Lantai 4" to listOf("Kamar 401", "Kamar 402", "Kamar 403", "Kamar 404", "Kamar 405"),
        "Fasilitas Umum" to listOf("Dapur Utama", "Area Parkir", "Rooftop / Jemuran", "Lobi / Ruang Tamu")
    )
}

data class ComplaintListUiState(
    val complaints: List<Complaint> = emptyList(),
    val selectedStatusFilter: String? = null, // null = Semua
    val selectedFloorFilter: String? = null,  // null = Semua
    val selectedKostFilter: String? = null,   // null = Semua Kos
    val searchQuery: String = "",
    val isAscendingDate: Boolean = false,     // false = Terbaru (DESC), true = Terlama (ASC)
    val activeRole: UserRole = UserRole.TENANT
)

data class ComplaintFormUiState(
    val id: Int = 0,
    val kostName: String = ComplaintOptions.kostList.first(),
    val title: String = "",
    val category: String = ComplaintOptions.categories.first(),
    val description: String = "",
    val location: String = "",
    val tenantName: String = "",
    val floor: String = ComplaintOptions.floors.first(),
    val roomNumber: String = ComplaintOptions.roomsByFloor["Lantai 1"]?.first() ?: "",
    val priority: String = ComplaintOptions.priorities[1],
    val status: String = ComplaintStatus.PENDING,
    val titleError: String? = null,
    val tenantNameError: String? = null,
    val roomNumberError: String? = null,
    val locationError: String? = null,
    val descriptionError: String? = null,
    val isEditMode: Boolean = false
)

fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return formatter.format(Date(millis))
}
