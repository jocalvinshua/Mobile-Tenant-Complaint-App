package com.example.tenantcomplaintapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tenantcomplaintapp.data.Complaint
import com.example.tenantcomplaintapp.ui.state.ComplaintOptions
import com.example.tenantcomplaintapp.ui.state.ComplaintStatus
import com.example.tenantcomplaintapp.ui.state.UserRole
import com.example.tenantcomplaintapp.ui.state.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDetailScreen(
    complaint: Complaint?,
    activeRole: UserRole,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onUpdateStatus: (Complaint, String) -> Unit,
    onDispatchTechnician: (Complaint, String, Int) -> Unit,
    onDeleteConfirm: (Complaint) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Keluhan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (complaint != null) {
                        IconButton(onClick = { onEditClick(complaint.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Ubah Keluhan")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Keluhan",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (complaint == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Data keluhan tidak ditemukan.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatusBadge(status = complaint.status)

            Text(
                text = complaint.title,
                style = MaterialTheme.typography.titleLarge
            )

            // Card Ringkasan Keluhan & Informasi Kamar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailRow(label = "Gedung Kos", value = complaint.kostName.ifBlank { "Kost Utama" })
                    DetailRow(label = "Nama Penghuni", value = complaint.tenantName.ifBlank { "-" })
                    DetailRow(label = "Nomor Kamar", value = complaint.roomNumber.ifBlank { "-" })
                    DetailRow(label = "Lantai Kos", value = complaint.floor.ifBlank { "-" })
                    DetailRow(label = "Kategori", value = complaint.category)
                    DetailRow(label = "Prioritas", value = complaint.priority)
                    DetailRow(label = "Tanggal Lapor", value = formatDate(complaint.date))
                    HorizontalDivider()
                    Text("Deskripsi Masalah", style = MaterialTheme.typography.labelMedium)
                    Text(complaint.description, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Card Penugasan & Kedatangan Teknisi ke Kamar
            TechnicianDispatchCard(
                complaint = complaint,
                activeRole = activeRole,
                onDispatchTechnician = onDispatchTechnician,
                onUpdateStatus = onUpdateStatus
            )

            // Panel khusus Pemilik Kos untuk mengubah status secara manual
            if (activeRole == UserRole.OWNER) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Perbarui Status Pengerjaan (Pemilik Kos)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        ComplaintStatus.all.forEach { statusOption ->
                            val isSelected = complaint.status == statusOption
                            Button(
                                onClick = { onUpdateStatus(complaint, statusOption) },
                                enabled = !isSelected,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (isSelected) "$statusOption (Saat Ini)" else "Tandai: $statusOption"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && complaint != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Apakah kamu yakin ingin menghapus keluhan \"${complaint.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(complaint)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TechnicianDispatchCard(
    complaint: Complaint,
    activeRole: UserRole,
    onDispatchTechnician: (Complaint, String, Int) -> Unit,
    onUpdateStatus: (Complaint, String) -> Unit
) {
    var selectedTech by remember {
        mutableStateOf(
            if (complaint.technicianName.isNotBlank()) complaint.technicianName else ComplaintOptions.technicians.first()
        )
    }
    var selectedEta by remember {
        mutableIntStateOf(
            if (complaint.estimatedArrivalMinutes > 0) complaint.estimatedArrivalMinutes else 15
        )
    }
    var expandedTech by remember { mutableStateOf(false) }
    var expandedEta by remember { mutableStateOf(false) }

    val cardContainerColor = when (complaint.status) {
        ComplaintStatus.DONE -> Color(0xFFE8F5E9)
        ComplaintStatus.IN_PROGRESS -> Color(0xFFE3F2FD)
        else -> Color(0xFFFFF3E0)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Ikon Teknisi",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Status Kedatangan & Perbaikan Teknisi",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            when (complaint.status) {
                ComplaintStatus.DONE -> {
                    Text(
                        text = "✅ Perbaikan di ${complaint.roomNumber.ifBlank { "kamar" }} telah SELESAI dikerjakan oleh ${complaint.technicianName.ifBlank { "Teknisi" }}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1B5E20)
                    )
                }

                ComplaintStatus.IN_PROGRESS -> {
                    val techName = if (complaint.technicianName.isNotBlank()) complaint.technicianName else "Pak Budi (Teknisi)"
                    val targetRoom = if (complaint.roomNumber.isNotBlank()) "${complaint.roomNumber} (${complaint.floor})" else complaint.location
                    val tenantInfo = if (complaint.tenantName.isNotBlank()) "kamar penghuni ${complaint.tenantName}" else "kamar target"

                    Text(
                        text = "🚚 Teknisi $techName sedang DALAM PERJALANAN menuju ke $targetRoom untuk pengerjaan $tenantInfo.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "ETA Clock",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Estimasi Waktu Tiba di Kamar:",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "~ ${complaint.estimatedArrivalMinutes} Menit Lagi",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onUpdateStatus(complaint, ComplaintStatus.DONE) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tandai Perbaikan di Kamar Selesai")
                    }
                }

                else -> { // PENDING / Belum Dikerjakan
                    val roomText = if (complaint.roomNumber.isNotBlank()) "${complaint.roomNumber} (${complaint.floor})" else complaint.location
                    Text(
                        text = "⚠️ Status: Keluhan di $roomText BELUM DIKERJAKAN. Pengiriman teknisi akan langsung menjadwalkan perbaikan ke kamar penghuni (${complaint.tenantName.ifBlank { "-" }}).",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // Jika role adalah OWNER / Pemilik Kos atau Tombol Kirim Cepat
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tugaskan Teknisi & Tentukan Waktu Kedatangan:",
                            style = MaterialTheme.typography.labelMedium
                        )

                        // Dropdown Pilih Teknisi
                        ExposedDropdownMenuBox(
                            expanded = expandedTech,
                            onExpandedChange = { expandedTech = !expandedTech }
                        ) {
                            OutlinedTextField(
                                value = selectedTech,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Teknisi") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTech) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedTech,
                                onDismissRequest = { expandedTech = false }
                            ) {
                                ComplaintOptions.technicians.forEach { tech ->
                                    DropdownMenuItem(
                                        text = { Text(tech) },
                                        onClick = {
                                            selectedTech = tech
                                            expandedTech = false
                                        }
                                    )
                                }
                            }
                        }

                        // Dropdown Estimasi Menit
                        ExposedDropdownMenuBox(
                            expanded = expandedEta,
                            onExpandedChange = { expandedEta = !expandedEta }
                        ) {
                            OutlinedTextField(
                                value = "$selectedEta Menit",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Estimasi Waktu Tiba (Menit)") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEta) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedEta,
                                onDismissRequest = { expandedEta = false }
                            ) {
                                ComplaintOptions.etaOptions.forEach { eta ->
                                    DropdownMenuItem(
                                        text = { Text("$eta Menit") },
                                        onClick = {
                                            selectedEta = eta
                                            expandedEta = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onDispatchTechnician(complaint, selectedTech, selectedEta)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🚚 Kirim Teknisi ke ${complaint.roomNumber.ifBlank { "Kamar" }} (~$selectedEta mnt)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}