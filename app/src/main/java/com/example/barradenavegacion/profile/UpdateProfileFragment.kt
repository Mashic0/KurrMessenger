package com.example.barradenavegacion.profile

import com.example.barradenavegacion.auth.AuthViewModel
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.example.barradenavegacion.ProviderType
import com.example.barradenavegacion.R
import com.example.barradenavegacion.databinding.FragmentUpdateProfileBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class UpdateProfileFragment : Fragment() {

    private var _binding: FragmentUpdateProfileBinding? = null
    private val binding get() = _binding!!
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private var imageUri: Uri? = null

    private val authViewModel: AuthViewModel by activityViewModels()
    private val userViewModel: UserSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeUser()
        setupListeners()
        observeUpdateResult()
    }

    private fun setupListeners() {
        binding.btnEnterUpdate.setOnClickListener { validateAndSave() }
        binding.btnClose.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
        binding.tiEtEditBirthday.setOnClickListener { showDatePicker() }
        binding.ivProfilePicture.setOnClickListener { pickImage() }
        binding.btnSelectProfilePicture.setOnClickListener { pickImage() }

        binding.topAppBar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun pickImage() {
        getContent.launch("image/*")
    }

    private fun observeUser() {
        userViewModel.user.observe(viewLifecycleOwner) { user ->
            binding.tiEtEditFirstName.setText(user.firstName)
            binding.tiEtEditLastName.setText(user.lastName)
            binding.tiEtEditMail.setText(user.mail)
            binding.tiEtEditBirthday.setText(user.birthday)

            if (user.urlPhoto.isNotEmpty()) {
                Glide.with(this)
                    .load(user.urlPhoto)
                    .into(binding.ivProfilePicture)
            }

            val isGoogle = user.provider == ProviderType.GOOGLE.name

            // Para usuarios de Google, deshabilitar edición de email
            binding.tiEtEditMail.isEnabled = !isGoogle
            binding.tilEditMail.isEnabled = !isGoogle

            if (isGoogle) {
                binding.tilEditMail.helperText = "El correo de Google no se puede modificar"
            }
        }
    }

    private val getContent =
        registerForActivityResult(ActivityResultContracts.GetContent()) {
            imageUri = it
            binding.ivProfilePicture.setImageURI(it)
        }

    private fun validateAndSave() {
        val firstName = binding.tiEtEditFirstName.text.toString()
        val lastName = binding.tiEtEditLastName.text.toString()
        val mail = binding.tiEtEditMail.text.toString()
        val birthday = binding.tiEtEditBirthday.text.toString()

        if (firstName.isBlank() || lastName.isBlank() || mail.isBlank() || birthday.isBlank()) {
            Snackbar.make(binding.btnEnterUpdate, "Completa todos los campos", Snackbar.LENGTH_SHORT).show()
            return
        }

        val date = LocalDate.parse(birthday, formatter)
        if (date.isAfter(LocalDate.now())) {
            Toast.makeText(requireContext(), "Fecha inválida", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        userViewModel.updateUser(firstName, lastName, mail, birthday, imageUri, uid)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showAlert() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Error")
        builder.setMessage("Se ha producido un error actualizando al usuario")
        builder.setPositiveButton("Aceptar", null)
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun observeUpdateResult() {
        userViewModel.updateStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Perfil actualizado", Toast.LENGTH_SHORT).show()
                requireActivity().supportFragmentManager.popBackStack()
            } else {
                showAlert()
            }
        }
    }

    private fun showDatePicker() {
        val calendarOpenAt = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendarOpenAt.set(2000, Calendar.JANUARY, 1, 0, 0, 0)
        calendarOpenAt.set(Calendar.MILLISECOND, 0)
        val openDate = calendarOpenAt.timeInMillis

        val calendarMin = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendarMin.add(Calendar.YEAR, -100)
        val minDate = calendarMin.timeInMillis

        val calendarMax = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendarMax.add(Calendar.YEAR, -10)
        val maxDate = calendarMax.timeInMillis

        val constraints = CalendarConstraints.Builder()
            .setStart(minDate)
            .setEnd(maxDate)
            .setOpenAt(openDate)
            .build()

        val datePickerBuilder = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Seleccione fecha de nacimiento")
            .setCalendarConstraints(constraints)

        if (binding.tiEtEditBirthday.text.toString().isNotEmpty()) {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                dateFormat.timeZone = TimeZone.getTimeZone("UTC")
                val parsedDate = dateFormat.parse(binding.tiEtEditBirthday.text.toString())
                parsedDate?.let {
                    datePickerBuilder.setSelection(it.time)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val datePicker = datePickerBuilder.build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            dateFormat.timeZone = TimeZone.getTimeZone("UTC")
            val formattedDate = dateFormat.format(Date(selection))
            binding.tiEtEditBirthday.setText(formattedDate)
        }

        datePicker.addOnNegativeButtonClickListener {
            binding.tiEtEditBirthday.clearFocus()
        }

        datePicker.addOnDismissListener {
            binding.tiEtEditBirthday.clearFocus()
        }

        datePicker.show(childFragmentManager, "MATERIAL_DATE_PICKER")
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.visibility = View.GONE
    }

    override fun onStop() {
        super.onStop()
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.visibility = View.VISIBLE
    }
}