package com.example.tenantcomplaintapp.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tenantcomplaintapp.data.Complaint
import com.example.tenantcomplaintapp.ui.state.*
import com.example.tenantcomplaintapp.ui.theme.StatusDoneColor
import com.example.tenantcomplaintapp.ui.theme.StatusInProgressColor
import com.example.tenantcomplaintapp.ui.theme.StatusPendingColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintListScreen(
    uiState: ComplaintListUiState,
    snackbarHostState: SnackbarHostState,
    onRoleChange: (UserRole) -> Unit,
    onStatusFilterChange: (String?) -> Unit,
    onFloorFilterChange: (String?) -> Unit,
    onKostFilterChange: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSortOrder: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onItemLongClick: (Int) -> Unit,
    onDeleteConfirm: (Complaint) -> Unit
) {
    var complaintToDelete by remember { mutableStateOf<Complaint?>(null) }

    val filteredAndSortedComplaints = remember(
        uiState.complaints,
        uiState.selectedStatusFilter,
        uiState.selectedFloorFilter,
        uiState.selectedKostFilter,
        uiState.searchQuery,
        uiState.isAscendingDate
    ) {
        uiState.complaints
            .filter { complaint ->
                val matchesStatus = uiState.selectedStatusFilter == null || complaint.status == uiState.selectedStatusFilter
                val matchesFloor = uiState.selectedFloorFilter == null || complaint.floor == uiState.selectedFloorFilter
                val matchesKost = uiState.selectedKostFilter == null || complaint.kostName == uiState.selectedKostFilter
                val matchesSearch = uiState.searchQuery.isBlank() || complaint.title.contains(uiState.searchQuery, ignoreCase = true)
                matchesStatus && matchesFloor && matchesKost && matchesSearch
            }
            .let { list ->
                if (uiState.isAscendingDate) {
                    list.sortedBy { it.date }
                } else {
                    list.sortedByDescending { it.date }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KostCare") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Toggle cepat antara mode Penghuni & Pemilik Kos
                    FilterChip(
                        selected = uiState.activeRole == UserRole.OWNER,
                        onClick = {
                            val nextRole = if (uiState.activeRole == UserRole.TENANT) {
                                UserRole.OWNER
                            } else {
                                UserRole.TENANT
                            }
                            onRoleChange(nextRole)
                        },
                        label = { Text(uiState.activeRole.label) },
                        modifier = Modifier.padding(end = 12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            labelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            // Penghuni mengajukan keluhan lewat FAB
            if (uiState.activeRole == UserRole.TENANT) {
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Keluhan",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Field Pencarian & Tombol Sort
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Cari judul keluhan...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Ikon Cari"
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus Pencarian"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                // Tombol Pengurutan Berdasarkan Tanggal
                FilterChip(
                    selected = uiState.isAscendingDate,
                    onClick = onToggleSortOrder,
                    label = {
                        Text(if (uiState.isAscendingDate) "Terlama" else "Terbaru")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Urutkan Tanggal",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            // Filter berdasarkan Gedung / Nama Kos
            KostFilterRow(
                selectedKost = uiState.selectedKostFilter,
                onSelectKost = onKostFilterChange
            )

            // Filter berdasarkan status
            StatusFilterRow(
                selectedStatus = uiState.selectedStatusFilter,
                onSelectStatus = onStatusFilterChange
            )

            // Filter berdasarkan lantai
            FloorFilterRow(
                selectedFloor = uiState.selectedFloorFilter,
                onSelectFloor = onFloorFilterChange
            )

            if (filteredAndSortedComplaints.isEmpty()) {
                EmptyComplaintState(
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredAndSortedComplaints,
                        key = { it.id }
                    ) { complaint ->
                        SwipeableComplaintCard(
                            complaint = complaint,
                            onClick = { onItemClick(complaint.id) },
                            onLongClick = { onItemLongClick(complaint.id) },
                            onSwipeToDelete = { complaintToDelete = complaint }
                        )
                    }
                }
            }
        }
    }

    // Konfirmasi AlertDialog sebelum menghapus data
    complaintToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { complaintToDelete = null },
            title = { Text("Hapus Keluhan?") },
            text = { Text("Keluhan \"${item.title}\" akan dihapus secara permanen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteConfirm(item)
                        complaintToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { complaintToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun KostFilterRow(
    selectedKost: String?,
    onSelectKost: (String?) -> Unit
) {
    val options = listOf<String?>(null) + ComplaintOptions.kostList
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { kost ->
            FilterChip(
                selected = selectedKost == kost,
                onClick = { onSelectKost(kost) },
                label = { Text(kost ?: "Semua Kos") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            )
        }
    }
}

@Composable
private fun StatusFilterRow(
    selectedStatus: String?,
    onSelectStatus: (String?) -> Unit
) {
    val options = listOf<String?>(null) + ComplaintStatus.all
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { status ->
            FilterChip(
                selected = selectedStatus == status,
                onClick = { onSelectStatus(status) },
                label = { Text(status ?: "Semua Status") }
            )
        }
    }
}

@Composable
private fun FloorFilterRow(
    selectedFloor: String?,
    onSelectFloor: (String?) -> Unit
) {
    val options = listOf<String?>(null) + ComplaintOptions.floors
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { floor ->
            FilterChip(
                selected = selectedFloor == floor,
                onClick = { onSelectFloor(floor) },
                label = { Text(floor ?: "Semua Lantai") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun SwipeableComplaintCard(
    complaint: Complaint,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSwipeToDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onSwipeToDelete()
                false // Tahan posisi sampai user menekan "Hapus" di AlertDialog
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Geser untuk hapus",
                    tint = Color.White
                )
            }
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Menggunakan Image + urutan modifier benar (size -> clip -> background -> padding)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Ikon kategori ${complaint.category}",
                        modifier = Modifier.size(22.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = complaint.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(status = complaint.status)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = buildString {
                            if (complaint.kostName.isNotBlank()) {
                                append("${complaint.kostName} • ")
                            }
                            if (complaint.tenantName.isNotBlank()) {
                                append("Penghuni: ${complaint.tenantName} • ")
                            }
                            if (complaint.roomNumber.isNotBlank()) {
                                append("${complaint.roomNumber} (${complaint.floor}) • ")
                            } else if (complaint.location.isNotBlank()) {
                                append("${complaint.location} • ")
                            }
                            append(complaint.category)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = complaint.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (complaint.isTechnicianDispatched || complaint.status == ComplaintStatus.IN_PROGRESS) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "🚚 ${complaint.technicianName.ifBlank { "Teknisi" }} (Tiba ~${complaint.estimatedArrivalMinutes} mnt di ${complaint.roomNumber.ifBlank { "kamar" }})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val badgeColor = when (status) {
        ComplaintStatus.DONE -> StatusDoneColor
        ComplaintStatus.IN_PROGRESS -> StatusInProgressColor
        else -> StatusPendingColor
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(badgeColor.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = badgeColor
        )
    }
}

@Composable
private fun EmptyComplaintState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            imageVector = Icons.Default.Home,
            contentDescription = "Belum ada keluhan",
            modifier = Modifier.size(64.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Belum ada keluhan tercatat",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tekan tombol + untuk mengajukan keluhan fasilitas kost.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}