package com.vetclinic.app.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.entity.category
import com.example.huellitas.repository.PetInput
import com.example.huellitas.utils.DateUtils
import com.example.huellitas.viewmodel.AuthViewModel
import com.example.huellitas.viewmodel.PetViewModel
import com.example.huellitas.viewmodel.rememberViewModelFactory
import com.vetclinic.app.ui.screens.owner.AddPetScreen
import com.vetclinic.app.ui.screens.owner.HomeScreen
import com.vetclinic.app.ui.screens.owner.MyPetsScreen
import com.vetclinic.app.ui.screens.owner.OwnerPet
import com.vetclinic.app.ui.screens.owner.PetProfileDetail
import com.vetclinic.app.ui.screens.owner.PetProfileScreen
import com.vetclinic.app.ui.screens.veterinary.Patient
import com.vetclinic.app.ui.screens.veterinary.PetFormScreen
import com.vetclinic.app.ui.screens.veterinary.PetListScreen

/**
 * Rutas de mascotas:
 * Home, My pets, Add pet, Pet profile (dueño) y Patients, Pet form (veterinario).
 */
fun NavGraphBuilder.petGraph(navController: NavHostController) {

    composable(Routes.HOME) {
        val factory = rememberViewModelFactory()
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        val petViewModel: PetViewModel = viewModel(factory = factory)

        val user by authViewModel.currentUser.collectAsState()
        val pets by petViewModel.myPets.collectAsState()

        HomeScreen(
            userName = user?.fullName ?: "",
            pets = pets.map { it.name },
            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
            onPetClick = { petName -> navController.navigate(Routes.petProfile(petName)) },
            onAddPet = { navController.navigate(Routes.ADD_PET) },
            onBookAppointment = { navController.navigate(Routes.BOOK_APPOINTMENT) },
            onNavigate = { index -> navController.navigateTab(ownerTabRoute(index), Routes.HOME) }
        )
    }

    composable(Routes.MY_PETS) {
        val petViewModel: PetViewModel = viewModel(factory = rememberViewModelFactory())
        val pets by petViewModel.myPets.collectAsState()

        MyPetsScreen(
            pets = pets.map { it.toOwnerPet() },
            onBack = { navController.popBackStack() },
            onPetClick = { pet -> navController.navigate(Routes.petProfile(pet.name)) },
            onAddPet = { navController.navigate(Routes.ADD_PET) },
            onNavigate = { index -> navController.navigateTab(ownerTabRoute(index), Routes.HOME) }
        )
    }

    composable(Routes.ADD_PET) {
        val petViewModel: PetViewModel = viewModel(factory = rememberViewModelFactory())
        val error by petViewModel.error.collectAsState()
        ShowError(error) { petViewModel.clearError() }

        AddPetScreen(
            onBack = { navController.popBackStack() },
            onSave = { form ->
                petViewModel.addMyPet(
                    PetInput(
                        name = form.name,
                        species = form.species,
                        breed = form.breed,
                        age = form.age,
                        sex = form.sex,
                        weightKg = form.weightKg,
                        notes = form.notes
                    )
                ) { navController.popBackStack() }
            }
        )
    }

    composable(
        route = Routes.PET_PROFILE,
        arguments = listOf(navArgument("petName") { type = NavType.StringType })
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: ""
        val petViewModel: PetViewModel = viewModel(factory = rememberViewModelFactory())
        val pet by remember(petName) { petViewModel.observeMyPet(petName) }.collectAsState(initial = null)

        PetProfileScreen(
            petName = petName,
            detail = pet?.toProfileDetail(),
            onBack = { navController.popBackStack() },
            onVaccinationHistory = { navController.navigate(Routes.vaccinationHistory(petName)) },
            onMedicalHistory = { navController.navigate(Routes.medicalHistory(petName)) },
            onBookAppointment = { navController.navigate(Routes.BOOK_APPOINTMENT) }
        )
    }

    composable(Routes.PET_LIST) {
        val petViewModel: PetViewModel = viewModel(factory = rememberViewModelFactory())
        val patients by petViewModel.patients.collectAsState()

        PetListScreen(
            patients = patients.map { row ->
                Patient(
                    name = row.pet.name,
                    breed = row.pet.breed,
                    owner = row.ownerName,
                    lastVisit = row.pet.lastVisitAt?.let { DateUtils.formatDate(it) } ?: "—",
                    category = row.pet.category()
                )
            },
            onPatientClick = { patient ->
                navController.navigate(Routes.newConsultation(patient.name, patient.breed, patient.owner))
            },
            onAddPet = { navController.navigate(Routes.PET_FORM) },
            onNavigate = { index -> navController.navigateTab(vetTabRoute(index), Routes.DASHBOARD) }
        )
    }

    composable(Routes.PET_FORM) {
        val petViewModel: PetViewModel = viewModel(factory = rememberViewModelFactory())
        val owners by petViewModel.owners.collectAsState()
        val error by petViewModel.error.collectAsState()
        ShowError(error) { petViewModel.clearError() }

        LaunchedEffect(Unit) { petViewModel.loadOwners() }

        PetFormScreen(
            owners = owners.map { it.name },
            onBack = { navController.popBackStack() },
            onSave = { form ->
                petViewModel.registerPet(
                    ownerName = form.owner,
                    input = PetInput(
                        name = form.name,
                        species = form.species,
                        breed = form.breed,
                        age = form.age,
                        sex = form.sex,
                        weightKg = form.weightKg,
                        microchip = form.microchip,
                        notes = form.notes
                    )
                ) { navController.popBackStack() }
            }
        )
    }
}

/* ---------- Ayudas ---------- */

// muestra el error una vez como mensaje flotante
@Composable
private fun ShowError(error: String?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            onShown()
        }
    }
}

private fun Pet.toOwnerPet() = OwnerPet(
    name = name,
    species = species,
    breed = breed,
    age = DateUtils.ageLabel(ageYears),
    vaccinesUpToDate = vaccinesUpToDate
)

private fun Pet.toProfileDetail() = PetProfileDetail(
    species = species,
    breed = breed.ifBlank { "—" },
    age = DateUtils.ageLabel(ageYears),
    sex = sex,
    weight = weightKg?.let { "$it kg" } ?: "—",
    color = color.ifBlank { "—" },
    vaccinesUpToDate = vaccinesUpToDate
)