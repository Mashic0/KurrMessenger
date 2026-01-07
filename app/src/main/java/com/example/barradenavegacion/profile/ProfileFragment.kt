package com.example.barradenavegacion.profile

import com.example.barradenavegacion.auth.AuthViewModel
import android.content.Intent
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import com.bumptech.glide.Glide
import com.example.barradenavegacion.LoginActivity
import com.example.barradenavegacion.ProviderType
import com.example.barradenavegacion.R
import com.example.barradenavegacion.databinding.FragmentProfileBinding
import java.time.format.DateTimeFormatter

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val userSharedViewModel: UserSharedViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userSharedViewModel.user.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            binding.tvName.text = "${user.firstName} ${user.lastName}"
            binding.tvMail.text = user.mail
            binding.tvProvider.text = user.provider

            val imgUrl = user.urlPhoto
            if (imgUrl != "") {
                Glide.with(this)
                    .load(imgUrl)
                    .into(binding.ivProfilePicture)
            }

            val birthday = user.birthday
            if (birthday != "") {
                try {
                    val date = formatter.parse(birthday)
                    val dateFormatter = formatter.format(date)
                    binding.tvBirthday.text = dateFormatter
                } catch (e: Exception) {
                    binding.tvBirthday.text = birthday
                }
            } else {
                binding.tvBirthday.text = "No especificado"
            }
        }

        setup()
    }

    private fun setup() {
        logOut()

        binding.btnEnterUpdate.setOnClickListener {
            updateButton()
        }

        binding.btnPassword.setOnClickListener {
            val provider = userSharedViewModel.user.value?.provider
            if (provider == ProviderType.GOOGLE.name) {
                AlertDialog.Builder(requireContext())
                    .setTitle("No disponible")
                    .setMessage("Los usuarios de Google no pueden cambiar la contraseña desde aquí.")
                    .setPositiveButton("Aceptar", null)
                    .show()
            } else {
                passwordButton()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateButton() {
        val fragmentUpdate = UpdateProfileFragment()
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragmentUpdate)
            .addToBackStack(null)
            .commit()
    }

    private fun passwordButton() {
        val fragmentUpdate = UpdatePasswordFragment()
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragmentUpdate)
            .addToBackStack(null)
            .commit()
    }

    private fun logOut() {
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.btnLogOut -> {
                    showLogoutConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que deseas cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                performLogout()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun performLogout() {
        authViewModel.logout()

        // Limpiar el back stack
        requireActivity().supportFragmentManager.apply {
            repeat(backStackEntryCount) {
                popBackStack()
            }
        }

        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }
}