package com.example.barradenavegacion

import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExtraFunctions {

    public fun validateMail(tilMail: TextInputLayout, tiEtMail: TextInputEditText): Boolean {
        var mail = tiEtMail.text.toString()
        val patron = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}\$"
        val regex = Regex(patron)
        if (regex.matches(mail)) {
            tilMail.error = null
            return true
        } else {
            tilMail.error = "El email no es válido"
            return false
        }
    }

   public fun validateTwoStepsPassword(tilPass1: TextInputLayout, tilPass2: TextInputLayout, tiEtPassword1: TextInputEditText, tiEtPassword2: TextInputEditText): Boolean {
        var password1 = tiEtPassword1.text.toString()
        var password2 = tiEtPassword2.text.toString()
        val pattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,12}$"
        val regex = Regex(pattern)
        if (regex.matches(password1)) {
            tilPass1.error = null
        } else {
            tilPass1.error = "8 - 12 caracteres, una mayúscula, una minúscula y un número"
            return false
        }

        if (password1 == password2) {
            tilPass2.error = null
        } else {
            tilPass2.error = "Las contraseñas no coinciden"
            return false
        }

        return true
   }

    public fun validatePassword(tilPassword: TextInputLayout, tiEtPassword: TextInputEditText): Boolean {
        var password = tiEtPassword.text.toString()
        val pattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,12}$"
        val regex = Regex(pattern)
        if (regex.matches(password)) {
            tilPassword.error = null
            return true
        } else {
            tilPassword.error = "8 - 12 caracteres, una mayúscula, una minúscula y un número"
            return false
        }
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

}