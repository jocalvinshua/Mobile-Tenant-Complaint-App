package com.example.tenantcomplaintapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tenantcomplaintapp.data.Complaint
import com.example.tenantcomplaintapp.data.ComplaintDao
import com.example.tenantcomplaintapp.ui.state.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ComplaintViewModel(private val complaintDao: ComplaintDao) : ViewModel() {

    private val _activeRole = MutableStateFlow(UserRole.TENANT)
    private val _selectedStatusFilter = MutableStateFlow<String?>(null)
    private val _selectedFloorFilter = MutableStateFlow<String?>(null)
    private val _selectedKostFilter = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isAscendingDate = MutableStateFlow(false)

    private data class FilterState(
        val statusFilter: String?,
        val floorFilter: String?,
        val kostFilter: String?,
        val query: String,
        val isAsc: Boolean,
        val role: UserRole
    )

    private val _filterState = combine(
        combine(_selectedStatusFilter, _selectedFloorFilter, _selectedKostFilter, ::Triple),
        combine(_searchQuery, _isAscendingDate, _activeRole, ::Triple)
    ) { (status, floor, kost), (query, isAsc, role) ->
        FilterState(status, floor, kost, query, isAsc, role)
    }

    val listUiState: StateFlow<ComplaintListUiState> = combine(
        complaintDao.getAllComplaints(),
        _filterState
    ) { complaints, filters ->
        ComplaintListUiState(
            complaints = complaints,
            selectedStatusFilter = filters.statusFilter,
            selectedFloorFilter = filters.floorFilter,
            selectedKostFilter = filters.kostFilter,
            searchQuery = filters.query,
            isAscendingDate = filters.isAsc,
            activeRole = filters.role
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ComplaintListUiState()
    )

    private val _formUiState = MutableStateFlow(ComplaintFormUiState())
    val formUiState: StateFlow<ComplaintFormUiState> = _formUiState.asStateFlow()

    fun setRole(role: UserRole) {
        _activeRole.value = role
    }

    fun setStatusFilter(filter: String?) {
        _selectedStatusFilter.value = filter
    }

    fun setFloorFilter(filter: String?) {
        _selectedFloorFilter.value = filter
    }

    fun setKostFilter(filter: String?) {
        _selectedKostFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSortOrder() {
        _isAscendingDate.value = !_isAscendingDate.value
    }

    fun prepareForm(id: Int?) {
        if (id == null || id <= 0) {
            _formUiState.value = ComplaintFormUiState(isEditMode = false)
        } else {
            val existing = listUiState.value.complaints.find { it.id == id }
            if (existing != null) {
                _formUiState.value = ComplaintFormUiState(
                    id = existing.id,
                    kostName = if (existing.kostName.isNotBlank()) existing.kostName else ComplaintOptions.kostList.first(),
                    title = existing.title,
                    category = existing.category,
                    description = existing.description,
                    location = existing.location,
                    tenantName = existing.tenantName,
                    floor = if (existing.floor.isNotBlank()) existing.floor else ComplaintOptions.floors.first(),
                    roomNumber = if (existing.roomNumber.isNotBlank()) existing.roomNumber else existing.location,
                    priority = existing.priority,
                    status = existing.status,
                    isEditMode = true
                )
            }
        }
    }

    fun onKostNameChange(newKostName: String) {
        _formUiState.update { it.copy(kostName = newKostName) }
    }

    fun onTitleChange(newTitle: String) {
        _formUiState.update {
            it.copy(
                title = newTitle,
                titleError = if (newTitle.isBlank()) "Judul tidak boleh kosong" else null
            )
        }
    }

    fun onTenantNameChange(newName: String) {
        _formUiState.update {
            it.copy(
                tenantName = newName,
                tenantNameError = if (newName.isBlank()) "Nama penghuni tidak boleh kosong" else null
            )
        }
    }

    fun onFloorChange(newFloor: String) {
        _formUiState.update {
            val rooms = ComplaintOptions.roomsByFloor[newFloor] ?: emptyList()
            val defaultRoom = rooms.firstOrNull() ?: ""
            it.copy(
                floor = newFloor,
                roomNumber = defaultRoom,
                location = "$defaultRoom ($newFloor)"
            )
        }
    }

    fun onRoomNumberChange(newRoomNumber: String) {
        _formUiState.update {
            it.copy(
                roomNumber = newRoomNumber,
                location = if (newRoomNumber.isNotBlank()) "$newRoomNumber (${it.floor})" else "",
                roomNumberError = if (newRoomNumber.isBlank()) "Nomor kamar tidak boleh kosong" else null
            )
        }
    }

    fun onLocationChange(newLocation: String) {
        _formUiState.update {
            it.copy(
                location = newLocation,
                locationError = if (newLocation.isBlank()) "Lokasi tidak boleh kosong" else null
            )
        }
    }

    fun onCategoryChange(newCategory: String) {
        _formUiState.update { it.copy(category = newCategory) }
    }

    fun onPriorityChange(newPriority: String) {
        _formUiState.update { it.copy(priority = newPriority) }
    }

    fun onStatusChange(newStatus: String) {
        _formUiState.update { it.copy(status = newStatus) }
    }

    fun onDescriptionChange(newDescription: String) {
        _formUiState.update {
            it.copy(
                description = newDescription,
                descriptionError = if (newDescription.isBlank()) "Deskripsi tidak boleh kosong" else null
            )
        }
    }

    fun saveForm(): Boolean {
        val current = _formUiState.value
        val titleErr = if (current.title.isBlank()) "Judul tidak boleh kosong" else null
        val tenantNameErr = if (current.tenantName.isBlank()) "Nama penghuni tidak boleh kosong" else null
        val roomNumberErr = if (current.roomNumber.isBlank()) "Nomor kamar tidak boleh kosong" else null
        val descErr = if (current.description.isBlank()) "Deskripsi tidak boleh kosong" else null

        if (titleErr != null || tenantNameErr != null || roomNumberErr != null || descErr != null) {
            _formUiState.update {
                it.copy(
                    titleError = titleErr,
                    tenantNameError = tenantNameErr,
                    roomNumberError = roomNumberErr,
                    descriptionError = descErr
                )
            }
            return false
        }

        val locationText = if (current.roomNumber.isNotBlank()) {
            "${current.roomNumber} (${current.floor})"
        } else {
            current.location.ifBlank { current.floor }
        }

        val complaint = Complaint(
            id = current.id,
            kostName = current.kostName,
            title = current.title.trim(),
            category = current.category,
            description = current.description.trim(),
            location = locationText.trim(),
            tenantName = current.tenantName.trim(),
            floor = current.floor,
            roomNumber = current.roomNumber.trim(),
            priority = current.priority,
            status = current.status,
            date = System.currentTimeMillis()
        )

        viewModelScope.launch(Dispatchers.IO) {
            if (current.isEditMode) {
                complaintDao.updateComplaint(complaint)
            } else {
                complaintDao.insertComplaint(complaint)
            }
        }
        return true
    }

    fun updateStatus(complaint: Complaint, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            complaintDao.updateComplaint(complaint.copy(status = newStatus))
        }
    }

    fun dispatchTechnician(complaint: Complaint, technicianName: String, estimatedMinutes: Int) {
        val updated = complaint.copy(
            technicianName = technicianName,
            estimatedArrivalMinutes = estimatedMinutes,
            isTechnicianDispatched = true,
            status = ComplaintStatus.IN_PROGRESS
        )
        viewModelScope.launch(Dispatchers.IO) {
            complaintDao.updateComplaint(updated)
        }
    }

    fun deleteComplaint(complaint: Complaint) {
        viewModelScope.launch(Dispatchers.IO) {
            complaintDao.deleteComplaint(complaint)
        }
    }

    fun getComplaintById(id: Int): Complaint? {
        return listUiState.value.complaints.find { it.id == id }
    }
}

class ComplaintViewModelFactory(private val complaintDao: ComplaintDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ComplaintViewModel::class.java)) {
            return ComplaintViewModel(complaintDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
