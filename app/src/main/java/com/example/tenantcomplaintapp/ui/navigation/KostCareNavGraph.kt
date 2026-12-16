package com.example.tenantcomplaintapp.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.tenantcomplaintapp.data.Complaint
import com.example.tenantcomplaintapp.ui.screens.ComplaintDetailScreen
import com.example.tenantcomplaintapp.ui.screens.ComplaintFormScreen
import com.example.tenantcomplaintapp.ui.screens.ComplaintListScreen
import com.example.tenantcomplaintapp.ui.state.ComplaintFormUiState
import com.example.tenantcomplaintapp.ui.state.ComplaintListUiState
import com.example.tenantcomplaintapp.ui.state.UserRole
import kotlinx.coroutines.launch

object KostCareRoutes {
    const val LIST = "complaint_list"
    const val DETAIL = "complaint_detail/{complaintId}"
    const val FORM = "complaint_form?complaintId={complaintId}"

    fun detailRoute(id: Int) = "complaint_detail/$id"
    fun formRoute(id: Int? = null) = if (id != null) "complaint_form?complaintId=$id" else "complaint_form"
}

@Composable
fun KostCareNavGraph(
    navController: NavHostController,
    listUiState: ComplaintListUiState,
    getComplaintById: (Int) -> Complaint?,
    formUiState: ComplaintFormUiState,
    onPrepareForm: (Int?) -> Unit,
    onRoleChange: (UserRole) -> Unit,
    onStatusFilterChange: (String?) -> Unit,
    onFloorFilterChange: (String?) -> Unit,
    onKostFilterChange: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSortOrder: () -> Unit,
    onFormKostNameChange: (String) -> Unit,
    onFormTitleChange: (String) -> Unit,
    onFormTenantNameChange: (String) -> Unit,
    onFormFloorChange: (String) -> Unit,
    onFormRoomNumberChange: (String) -> Unit,
    onFormLocationChange: (String) -> Unit,
    onFormCategoryChange: (String) -> Unit,
    onFormPriorityChange: (String) -> Unit,
    onFormStatusChange: (String) -> Unit,
    onFormDescriptionChange: (String) -> Unit,
    onSaveForm: () -> Boolean,
    onUpdateStatus: (Complaint, String) -> Unit,
    onDispatchTechnician: (Complaint, String, Int) -> Unit,
    onDeleteComplaint: (Complaint) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = KostCareRoutes.LIST
    ) {
        composable(KostCareRoutes.LIST) {
            ComplaintListScreen(
                uiState = listUiState,
                snackbarHostState = snackbarHostState,
                onRoleChange = onRoleChange,
                onStatusFilterChange = onStatusFilterChange,
                onFloorFilterChange = onFloorFilterChange,
                onKostFilterChange = onKostFilterChange,
                onSearchQueryChange = onSearchQueryChange,
                onToggleSortOrder = onToggleSortOrder,
                onAddClick = {
                    onPrepareForm(null)
                    navController.navigate(KostCareRoutes.formRoute())
                },
                onItemClick = { id ->
                    navController.navigate(KostCareRoutes.detailRoute(id))
                },
                onItemLongClick = { id ->
                    onPrepareForm(id)
                    navController.navigate(KostCareRoutes.formRoute(id))
                },
                onDeleteConfirm = { complaint ->
                    onDeleteComplaint(complaint)
                    scope.launch {
                        snackbarHostState.showSnackbar("Keluhan dihapus")
                    }
                }
            )
        }

        composable(
            route = KostCareRoutes.DETAIL,
            arguments = listOf(navArgument("complaintId") { type = NavType.IntType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getInt("complaintId") ?: 0
            val complaint = getComplaintById(complaintId)

            ComplaintDetailScreen(
                complaint = complaint,
                activeRole = listUiState.activeRole,
                snackbarHostState = snackbarHostState,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    onPrepareForm(id)
                    navController.navigate(KostCareRoutes.formRoute(id))
                },
                onUpdateStatus = { item, newStatus ->
                    onUpdateStatus(item, newStatus)
                    scope.launch {
                        snackbarHostState.showSnackbar("Status diubah menjadi \"$newStatus\"")
                    }
                },
                onDispatchTechnician = { item, techName, etaMinutes ->
                    onDispatchTechnician(item, techName, etaMinutes)
                    scope.launch {
                        snackbarHostState.showSnackbar("Teknisi $techName dikirim ke ${item.roomNumber.ifBlank { "kamar" }} (~$etaMinutes mnt)")
                    }
                },
                onDeleteConfirm = { item ->
                    onDeleteComplaint(item)
                    navController.popBackStack()
                    scope.launch {
                        snackbarHostState.showSnackbar("Keluhan dihapus")
                    }
                }
            )
        }

        composable(
            route = KostCareRoutes.FORM,
            arguments = listOf(
                navArgument("complaintId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            ComplaintFormScreen(
                uiState = formUiState,
                activeRole = listUiState.activeRole,
                onKostNameChange = onFormKostNameChange,
                onTitleChange = onFormTitleChange,
                onTenantNameChange = onFormTenantNameChange,
                onFloorChange = onFormFloorChange,
                onRoomNumberChange = onFormRoomNumberChange,
                onCategoryChange = onFormCategoryChange,
                onPriorityChange = onFormPriorityChange,
                onStatusChange = onFormStatusChange,
                onDescriptionChange = onFormDescriptionChange,
                onSaveClick = onSaveForm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}