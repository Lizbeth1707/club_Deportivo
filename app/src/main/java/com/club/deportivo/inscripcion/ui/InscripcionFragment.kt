package com.club.deportivo.inscripcion.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.club.deportivo.R
import com.club.deportivo.inscripcion.data.InscripcionDatabase
import com.club.deportivo.inscripcion.data.InscripcionRepository

class InscripcionFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val database = InscripcionDatabase.getDatabase(requireContext())
        val repository = InscripcionRepository(database.inscripcionDao())
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return InscripcionEquipoViewModel(repository) as T
                }
            }
        )[InscripcionEquipoViewModel::class.java]

        return ComposeView(requireContext()).apply {
            setContent {
                InscripcionEquipoScreen(
                    viewModel = viewModel,
                    onNavigateToEquiposInscritos = {
                        NavHostFragment.findNavController(this@InscripcionFragment)
                            .navigate(R.id.nav_equipos_inscritos)
                    }
                )
            }
        }
    }
}
