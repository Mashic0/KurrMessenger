package com.example.barradenavegacion

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.example.barradenavegacion.auth.AuthViewModel

class LoginActivity : AppCompatActivity() {
    private lateinit var btnSignInGoogle: Button
    private lateinit var btnRegister: Button
    private lateinit var btnNormalLogIn: Button
    private lateinit var tiEtLoginMail: TextInputEditText
    private lateinit var tilLoginMail: TextInputLayout
    private lateinit var tiEtPassword: TextInputEditText
    private lateinit var tilPassword: TextInputLayout
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var layoutMain: androidx.constraintlayout.widget.ConstraintLayout
    private val GOOGLE_SIGN_IN = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (authViewModel.hasActiveSession()) {
            goToMain()
            return
        }
        setContentView(R.layout.activity_login)
        initViews()
        observeLogin()
        observeNeedsPassword()
        setup()
        //checkSession()
    }

    private fun observeLogin() {
        authViewModel.loginStatus.observe(this) { success ->
            if (success) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                showAlert()
            }
        }
    }

    private fun observeNeedsPassword() {
        authViewModel.needsPassword.observe(this) { account ->
            showPasswordDialog(account)
        }
    }

    private fun setup() {
        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        btnNormalLogIn.setOnClickListener {
            if (ExtraFunctions().validateMail(tilLoginMail, tiEtLoginMail) &&
                ExtraFunctions().validatePassword(tilPassword, tiEtPassword)
            ) {
                authViewModel.loginWithEmail(
                    tiEtLoginMail.text.toString(),
                    tiEtPassword.text.toString()
                )
            }
        }

        btnSignInGoogle.setOnClickListener {
            val googleConf = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()

            val googleClient = GoogleSignIn.getClient(this, googleConf)
            googleClient.signOut()
            startActivityForResult(googleClient.signInIntent, GOOGLE_SIGN_IN)
        }
    }

    private fun checkSession() {
        if (authViewModel.hasActiveSession()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun showAlert() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Error")
        builder.setMessage("Se ha producido un error autenticando al usuario")
        builder.setPositiveButton("Aceptar", null)
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun showPasswordDialog(account: GoogleSignInAccount) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_set_password, null)
        val tilPassword1 = dialogView.findViewById<TextInputLayout>(R.id.tilPasswordDialog1)
        val tilPassword2 = dialogView.findViewById<TextInputLayout>(R.id.tilPasswordDialog2)
        val tiEtPassword1 = dialogView.findViewById<TextInputEditText>(R.id.tiEtPasswordDialog1)
        val tiEtPassword2 = dialogView.findViewById<TextInputEditText>(R.id.tiEtPasswordDialog2)

        AlertDialog.Builder(this)
            .setTitle("Configurar contraseña")
            .setMessage("Es tu primera vez con Google. Por seguridad, configura una contraseña.")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Continuar") { dialog, _ ->
                if (ExtraFunctions().validateTwoStepsPassword(
                        tilPassword1, tilPassword2, tiEtPassword1, tiEtPassword2
                    )) {
                    authViewModel.completeGoogleSignInWithPassword(
                        account,
                        tiEtPassword1.text.toString()
                    )
                    dialog.dismiss()
                }
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                authViewModel.logout()
                dialog.dismiss()
            }
            .show()
    }

    private fun initViews() {
        btnSignInGoogle = findViewById(R.id.btnSignInGoogle)
        btnRegister = findViewById(R.id.btnRegister)
        btnNormalLogIn = findViewById(R.id.btnNormalLogIn)
        tilLoginMail = findViewById(R.id.tilLoginMail)
        tiEtLoginMail = findViewById(R.id.tiEtLoginMail)
        tiEtPassword = findViewById(R.id.tiEtPassword)
        tilPassword = findViewById(R.id.tilPassword)
        layoutMain = findViewById(R.id.main)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == GOOGLE_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                authViewModel.firebaseAuthWithGoogle(account)
            } catch (e: ApiException) {
                showAlert()
            }
        }
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

}