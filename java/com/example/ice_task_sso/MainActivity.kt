package com.example.ice_task_sso

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var E_Mail: TextInputEditText
    private lateinit var SSO_GOOGLE: Button
    private lateinit var SSO_Microsoft: Button
    private lateinit var SSO: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        auth = FirebaseAuth.getInstance()



        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }

        E_Mail = findViewById<TextInputEditText>(R.id.email)
        SSO_GOOGLE = findViewById<Button>(R.id.SSO_Google)
        SSO_Microsoft = findViewById<Button>(R.id.SSO_Microsoft)
        SSO = findViewById<Button>(R.id.SSO)

        SSO.setOnClickListener {

            val E_Mail_Validate = E_Mail.text.toString().trim()

            if (E_Mail_Validate.isEmpty()) {
                Toast.makeText(this, "ERROR: E-MAIL CANNOT BE EMPTY", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "SUCCESS", Toast.LENGTH_SHORT).show()


            }
        }

        SSO_GOOGLE.setOnClickListener {
            signInWithGoogle()
        }
        SSO_Microsoft.setOnClickListener {
            signInWithMicrosoft()
        }

    }
    override fun onStart() {
        super.onStart()

        val currentUser = auth.currentUser
        if(currentUser != null){
            Log.d("AUTH","User is signed in: ${currentUser.email}")
        }else{
            Log.d("AUTH", "User is not signed in")
        }
    }

    private fun signInWithGoogle() {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(this)


        lifecycleScope.launch {

            try {

                val result = credentialManager.getCredential(this@MainActivity, request)

                val credential = result.credential

                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                val idToken = googleIdTokenCredential.idToken

                firebaseAuthWithGoogle(idToken)
            } catch (e: GetCredentialException) {

                Toast.makeText(this@MainActivity, "Google Sign-In Failed", Toast.LENGTH_SHORT)
                    .show()

                Log.e("Google Sign-In Error", e.message, e)
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)

            .addOnSuccessListener { authResult ->
                val user = authResult.user
                Toast.makeText(this, "Google Sign-In Successful", Toast.LENGTH_SHORT).show()
                println("User: ${user?.email}")
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Google Sign-In Failed", Toast.LENGTH_SHORT).show()
                println("Error: ${exception.message}")
            }
    }

    private fun signInWithMicrosoft() {

        val provider = OAuthProvider.newBuilder("microsoft.com")

        auth.startActivityForSignInWithProvider(
            this,
            provider.build()
        )

            .addOnSuccessListener { authResult ->
                val user = authResult.user
                Toast.makeText(this, "Microsoft Sign-In Successful", Toast.LENGTH_SHORT).show()
                println("User: ${user?.email}")
            }
            .addOnFailureListener { exception ->

                Toast.makeText(this, "Microsoft Sign-In Failed", Toast.LENGTH_SHORT).show()
                println("Error:${exception.message}")
            }
    }
}



