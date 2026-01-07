package com.example.barradenavegacion.profile

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.activityViewModels
import com.example.barradenavegacion.ExtraFunctions
import com.example.barradenavegacion.ProviderType
import com.example.barradenavegacion.R
import com.example.barradenavegacion.auth.AuthViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class UpdatePasswordFragment : Fragment() {

    private lateinit var tilOldPassword: TextInputLayout
    private lateinit var tilNewPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout
    private lateinit var tiEtOldPassword: TextInputEditText
    private lateinit var tiEtNewPassword: TextInputEditText
    private lateinit var tiEtConfirmPassword: TextInputEditText
    private lateinit var btnAccept: Button
    private lateinit var btnCancel: Button
    private lateinit var toolbar: Toolbar

    private val authViewModel: AuthViewModel by activityViewModels()
    private val userViewModel: UserSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_update_password, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Verificar si el usuario es de Google
        val user = userViewModel.user.value
        if (user?.provider == ProviderType.GOOGLE.name) {
            Toast.makeText(
                requireContext(),
                "Los usuarios de Google no pueden cambiar la contraseña",
                Toast.LENGTH_LONG
            ).show()
            requireActivity().supportFragmentManager.popBackStack()
            return
        }

        initViews(view)
        setupListeners()
        observePasswordChange()
    }

    private fun initViews(view: View) {
        tilOldPassword = view.findViewById(R.id.tilOldPassword)
        tilNewPassword = view.findViewById(R.id.tilNewPassword)
        tilConfirmPassword = view.findViewById(R.id.tilConfirmPassword)
        tiEtOldPassword = view.findViewById(R.id.tiEtOldPassword)
        tiEtNewPassword = view.findViewById(R.id.tiEtNewPassword)
        tiEtConfirmPassword = view.findViewById(R.id.tiEtNewPasswordConfirm)
        btnAccept = view.findViewById(R.id.btnAccept)
        btnCancel = view.findViewById(R.id.btnCancel)
        toolbar = view.findViewById(R.id.topAppBar)
    }

    private fun setupListeners() {
        toolbar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        btnAccept.setOnClickListener {
            changePassword()
        }

        btnCancel.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun changePassword() {
        val oldPassword = tiEtOldPassword.text.toString()
        val newPassword = tiEtNewPassword.text.toString()
        val confirmPassword = tiEtConfirmPassword.text.toString()

        if (oldPassword.isBlank()) {
            tilOldPassword.error = "Ingresa tu contraseña actual"
            return
        }

        if (!ExtraFunctions().validatePassword(tilNewPassword, tiEtNewPassword)) {
            return
        }

        if (newPassword != confirmPassword) {
            tilConfirmPassword.error = "Las contraseñas no coinciden"
            return
        }

        authViewModel.changePassword(oldPassword, newPassword)
    }

    private fun observePasswordChange() {
        authViewModel.passwordChangeStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(
                    requireContext(),
                    "Contraseña actualizada correctamente",
                    Toast.LENGTH_SHORT
                ).show()
                requireActivity().supportFragmentManager.popBackStack()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Error: Verifica tu contraseña actual",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_navigation)
            .visibility = View.GONE
    }

    override fun onStop() {
        super.onStop()
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_navigation)
            .visibility = View.VISIBLE
    }
}