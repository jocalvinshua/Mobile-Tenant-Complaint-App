package com.example.tenantcomplaintapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.tenantcomplaintapp.data.ComplaintDatabase
import com.example.tenantcomplaintapp.ui.navigation.KostCareNavGraph
import com.example.tenantcomplaintapp.ui.theme.KostCareTheme
import com.example.tenantcomplaintapp.ui.viewmodel.ComplaintViewModel
import com.example.tenantcomplaintapp.ui.viewmodel.ComplaintViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ComplaintViewModel by viewModels {
        ComplaintViewModelFactory(ComplaintDatabase.getDatabase(applicationContext).complaintDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KostCareTheme {
                val navController = rememberNavController()
                val listUiState by viewModel.listUiState.collectAsState()
                val formUiState by viewModel.formUiState.collectAsState()

                KostCareNavGraph(
                    navController = navController,
                    listUiState = listUiState,
                    getComplaintById = { id -> viewModel.getComplaintById(id) },
                    formUiState = formUiState,
                    onPrepareForm = { id -> viewModel.prepareForm(id) },
                    onRoleChange = { role -> viewModel.setRole(role) },
                    onStatusFilterChange = { filter -> viewModel.setStatusFilter(filter) },
                    onFloorFilterChange = { filter -> viewModel.setFloorFilter(filter) },
                    onKostFilterChange = { filter -> viewModel.setKostFilter(filter) },
                    onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                    onToggleSortOrder = { viewModel.toggleSortOrder() },
                    onFormKostNameChange = { kost -> viewModel.onKostNameChange(kost) },
                    onFormTitleChange = { title -> viewModel.onTitleChange(title) },
                    onFormTenantNameChange = { name -> viewModel.onTenantNameChange(name) },
                    onFormFloorChange = { floor -> viewModel.onFloorChange(floor) },
                    onFormRoomNumberChange = { room -> viewModel.onRoomNumberChange(room) },
                    onFormLocationChange = { location -> viewModel.onLocationChange(location) },
                    onFormCategoryChange = { category -> viewModel.onCategoryChange(category) },
                    onFormPriorityChange = { priority -> viewModel.onPriorityChange(priority) },
                    onFormStatusChange = { status -> viewModel.onStatusChange(status) },
                    onFormDescriptionChange = { description -> viewModel.onDescriptionChange(description) },
                    onSaveForm = { viewModel.saveForm() },
                    onUpdateStatus = { complaint, status -> viewModel.updateStatus(complaint, status) },
                    onDispatchTechnician = { complaint, techName, etaMinutes ->
                        viewModel.dispatchTechnician(complaint, techName, etaMinutes)
                    },
                    onDeleteComplaint = { complaint -> viewModel.deleteComplaint(complaint) }
                )
            }
        }
    }
}

