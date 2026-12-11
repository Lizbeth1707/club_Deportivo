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
import com.club.deportivo.ui.personas.ListaPersonasFragment
import com.club.deportivo.util.SessionManager

class EquiposInscritosFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val sessionManager = SessionManager(requireContext())
        val database = InscripcionDatabase.getDatabase(requireContext())
        val repository = InscripcionRepository(database.inscripcionDao())
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EquiposInscritosViewModel(repository) as T
                }
            }
        )[EquiposInscritosViewModel::class.java]

        viewModel.cargarConfiguracion(
            esAdmin = sessionManager.esAdmin(),
            dniDelegado = sessionManager.getDniDelegado()
        )

        return ComposeView(requireContext()).apply {
            setContent {
                EquiposInscritosScreen(
                    viewModel = viewModel,
                    onVerJugadores = { idEquipo, nombreEquipo ->
                        val args = Bundle().apply {
                            putLong(ListaPersonasFragment.ARG_EQUIPO_ID, idEquipo.toLong())
                            putString(ListaPersonasFragment.ARG_EQUIPO_NOMBRE, nombreEquipo)
                        }
                        NavHostFragment.findNavController(this@EquiposInscritosFragment)
                            .navigate(R.id.nav_personas, args)
                    }
                )
            }
        }
    }
}
