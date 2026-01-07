package com.example.barradenavegacion

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.barradenavegacion.data.local.SharedPreferencesManager
import com.example.barradenavegacion.data.models.User
import com.example.barradenavegacion.data.remote.repository.UserRepository
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import de.hdodenhof.circleimageview.CircleImageView
import com.example.barradenavegacion.auth.AuthViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class RegisterActivity : AppCompatActivity() {

    private lateinit var tiEtBirthday: TextInputEditText
    private lateinit var tiEtFirstName: TextInputEditText
    private lateinit var tiEtLastName: TextInputEditText
    private lateinit var tiEtMail: TextInputEditText
    private lateinit var tilMail: TextInputLayout
    private lateinit var tiEtPassword1: TextInputEditText
    private lateinit var tiEtPassword2: TextInputEditText
    private lateinit var tilPass1: TextInputLayout
    private lateinit var tilPass2: TextInputLayout
    private lateinit var btnContinue: Button
    private lateinit var imgBtnProfilePicture: CircleImageView
    private lateinit var btnSelectProfilePicture: Button
    private var imageUri: Uri? = null
    private val authViewModel: AuthViewModel by viewModels()

    private val getContent =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imgBtnProfilePicture.setImageURI(uri)
                Toast.makeText(this, "Imagen seleccionada", Toast.LENGTH_SHORT).show()
                imageUri = uri
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        initViews()
        setup()
        observeRegister()
    }

    private fun observeRegister() {
        authViewModel.registerStatus.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Registro completado", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                showAlert()
            }
        }
    }

    private fun initViews() {
        tiEtBirthday = findViewById(R.id.tiEtBirthday)
        tiEtFirstName = findViewById(R.id.tiEtFirstName)
        tiEtLastName = findViewById(R.id.tiEtLastName)
        tiEtMail = findViewById(R.id.tiEtMail)
        tilMail = findViewById(R.id.tilMail)
        tiEtPassword1 = findViewById(R.id.tiEtPassword1)
        tiEtPassword2 = findViewById(R.id.tiEtPassword2)
        btnContinue = findViewById(R.id.btnContinue)
        tilPass1 = findViewById(R.id.tilPass1)
        tilPass2 = findViewById(R.id.tilPass2)
        imgBtnProfilePicture = findViewById(R.id.imgBtnProfilePicture)
        btnSelectProfilePicture = findViewById(R.id.btnSelectProfilePicture)
    }

    private fun setup() {
        tiEtBirthday.setOnClickListener {
            showDatePicker()
        }
        btnContinue.setOnClickListener {
            register()
        }
        listOf(imgBtnProfilePicture, btnSelectProfilePicture).forEach { view ->
            view.setOnClickListener {
                getContent.launch("image/*")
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

        if (tiEtBirthday.text.toString().isNotEmpty()) {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                dateFormat.timeZone = TimeZone.getTimeZone("UTC")
                val parsedDate = dateFormat.parse(tiEtBirthday.text.toString())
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
            tiEtBirthday.setText(formattedDate)
        }

        datePicker.addOnNegativeButtonClickListener {
            tiEtBirthday.clearFocus()
        }

        datePicker.addOnDismissListener {
            tiEtBirthday.clearFocus()
        }

        datePicker.show(supportFragmentManager, "MATERIAL_DATE_PICKER")
    }

    private fun register() {
        val firstName = tiEtFirstName.text.toString()
        val lastName = tiEtLastName.text.toString()
        val mail = tiEtMail.text.toString()
        val password = tiEtPassword1.text.toString()
        val birthday = tiEtBirthday.text.toString()

        if (firstName.isBlank() || lastName.isBlank() ||
            mail.isBlank() || password.isBlank() || birthday.isBlank()
        ) {
            Snackbar.make(btnContinue, "Completa todos los campos", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (!ExtraFunctions().validateMail(tilMail, tiEtMail)) return
        if (!ExtraFunctions().validateTwoStepsPassword(
                tilPass1, tilPass2, tiEtPassword1, tiEtPassword2
            )
        ) return

        authViewModel.registerUser(
            firstName,
            lastName,
            mail,
            password,
            birthday,
            imageUri
        )
    }


    private fun showAlert() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Error")
        builder.setMessage("Correo ya registrado, prueba con otro")
        builder.setPositiveButton("Aceptar", null)
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun showHome(email: String, provider: ProviderType) {
        val homeIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("EMAIL", email)
            putExtra("PROVIDER", provider.name)
        }
        startActivity(homeIntent)
    }

}