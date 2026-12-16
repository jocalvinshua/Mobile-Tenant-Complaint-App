package com.example.tenantcomplaintapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tenantcomplaintapp.ui.state.ComplaintFormUiState
import com.example.tenantcomplaintapp.ui.state.ComplaintOptions
import com.example.tenantcomplaintapp.ui.state.ComplaintStatus
import com.example.tenantcomplaintapp.ui.state.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintFormScreen(
    uiState: ComplaintFormUiState,
    activeRole: UserRole,
    onKostNameChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onTenantNameChange: (String) -> Unit,
    onFloorChange: (String) -> Unit,
    onRoomNumberChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onPriorityChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSaveClick: () -> Boolean, // Return true jika validasi lolos & tersimpan
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (uiState.isEditMode) "Edit Keluhan" else "Ajukan Keluhan Baru")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        ComplaintFormContent(
            uiState = uiState,
            activeRole = activeRole,
            onKostNameChange = onKostNameChange,
            onTitleChange = onTitleChange,
            onTenantNameChange = onTenantNameChange,
            onFloorChange = onFloorChange,
            onRoomNumberChange = onRoomNumberChange,
            onCategoryChange = onCategoryChange,
            onPriorityChange = onPriorityChange,
            onStatusChange = onStatusChange,
            onDescriptionChange = onDescriptionChange,
            onSubmit = {
                if (onSaveClick()) {
                    val message = if (uiState.isEditMode) {
                        "Keluhan berhasil diperbarui"
                    } else {
                        "Keluhan berhasil diajukan"
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    onNavigateBack()
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
private fun ComplaintFormContent(
    uiState: ComplaintFormUiState,
    activeRole: UserRole,
    onKostNameChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onTenantNameChange: (String) -> Unit,
    onFloorChange: (String) -> Unit,
    onRoomNumberChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onPriorityChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val availableRooms = remember(uiState.floor) {
        ComplaintOptions.roomsByFloor[uiState.floor] ?: emptyList()
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DropdownField(
            label = "Pilih Gedung Kos",
            selectedOption = uiState.kostName,
            options = ComplaintOptions.kostList,
            onOptionSelected = onKostNameChange
        )

        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = { Text("Judul Keluhan *") },
            placeholder = { Text("Contoh: Keran kamar mandi bocor") },
            isError = uiState.titleError != null,
            supportingText = { uiState.titleError?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.tenantName,
            onValueChange = onTenantNameChange,
            label = { Text("Nama Penghuni Kamar *") },
            placeholder = { Text("Contoh: Ahmad Subagja") },
            isError = uiState.tenantNameError != null,
            supportingText = { uiState.tenantNameError?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        DropdownField(
            label = "Pilih Lantai Kos",
            selectedOption = uiState.floor,
            options = ComplaintOptions.floors,
            onOptionSelected = onFloorChange
        )

        SelectableOrCustomRoomField(
            label = "Nomor Kamar (${uiState.floor}) *",
            selectedRoom = uiState.roomNumber,
            roomOptions = availableRooms,
            onRoomSelected = onRoomNumberChange,
            isError = uiState.roomNumberError != null,
            errorMessage = uiState.roomNumberError
        )

        DropdownField(
            label = "Kategori Masalah",
            selectedOption = uiState.category,
            options = ComplaintOptions.categories,
            onOptionSelected = onCategoryChange
        )

        DropdownField(
            label = "Tingkat Prioritas",
            selectedOption = uiState.priority,
            options = ComplaintOptions.priorities,
            onOptionSelected = onPriorityChange
        )

        // Status bisa diubah di Form saat mode Edit atau oleh Pemilik Kos
        if (uiState.isEditMode || activeRole == UserRole.OWNER) {
            DropdownField(
                label = "Status Pengerjaan",
                selectedOption = uiState.status,
                options = ComplaintStatus.all,
                onOptionSelected = onStatusChange
            )
        }

        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = { Text("Deskripsi Masalah *") },
            placeholder = { Text("Jelaskan detail kerusakan atau keluhan...") },
            isError = uiState.descriptionError != null,
            supportingText = { uiState.descriptionError?.let { Text(it) } },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(if (uiState.isEditMode) "Simpan Perubahan" else "Kirim Keluhan")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectableOrCustomRoomField(
    label: String,
    selectedRoom: String,
    roomOptions: List<String>,
    onRoomSelected: (String) -> Unit,
    isError: Boolean,
    errorMessage: String?
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedRoom,
            onValueChange = onRoomSelected,
            label = { Text(label) },
            placeholder = { Text("Pilih atau ketik nomor kamar...") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            supportingText = { errorMessage?.let { Text(it) } },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
        )
        if (roomOptions.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                roomOptions.forEach { room ->
                    DropdownMenuItem(
                        text = { Text(room) },
                        onClick = {
                            onRoomSelected(room)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
