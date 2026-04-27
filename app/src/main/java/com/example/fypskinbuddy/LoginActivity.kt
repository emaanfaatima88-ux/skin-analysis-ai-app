package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import com.example.fypskinbuddy.databinding.ActivityLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private val TAG = "LoginActivity"
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // --- Entry Animation ---
        playEntryAnimation()

        // --- Configure Google Sign-In ---
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)!!
                    firebaseAuthWithCredential(GoogleAuthProvider.getCredential(account.idToken, null))
                } catch (e: ApiException) {
                    Log.w(TAG, "Google sign in failed", e)
                    Toast.makeText(this, "Google Sign In Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // --- Click Listeners ---
        binding.btnLogin.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            performLogin()
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.textSignupPrompt.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        binding.textForgotPassword.setOnClickListener { showForgotPasswordDialog() }

        binding.iconGoogle.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            signInWithGoogle()
        }
    }

    private fun playEntryAnimation() {
        binding.cardLogin.translationY = 1200f
        binding.cardLogin.alpha = 0f
        binding.appLogo.alpha = 0f
        binding.sloganLogin.alpha = 0f

        binding.cardLogin.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(1200)
            .setInterpolator(OvershootInterpolator(0.8f))
            .setStartDelay(200)
            .start()

        binding.appLogo.animate().alpha(1f).setDuration(800).setStartDelay(500).start()
        binding.sloganLogin.animate().alpha(1f).setDuration(800).setStartDelay(700).start()
    }

    private fun performLogin() {
        val email = binding.editTextEmail.text.toString().trim()
        val password = binding.editTextPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { checkAndRedirectUser() }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun checkAndRedirectUser() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name")
                    Toast.makeText(this, "Welcome back, $name!", Toast.LENGTH_SHORT).show()
                }

                // --- SHARED ELEMENT TRANSITION LOGIC ---
                // This captures the button and prepares it to morph into the next screen's header
                val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                    this,
                    binding.btnLogin, // The view that moves
                    "header_transition" // The unique transition name
                )

                val intent = Intent(this, SkinTypeSelection::class.java)
                startActivity(intent, options.toBundle())

                // We delay finish slightly so the animation isn't cut off
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)
            }
            .addOnFailureListener {
                val intent = Intent(this, SkinTypeSelection::class.java)
                startActivity(intent)
                finish()
            }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun firebaseAuthWithCredential(credential: AuthCredential) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { checkAndRedirectUser() }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Authentication failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showForgotPasswordDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Password Reset")
        val input = EditText(this).apply { hint = "Email Address" }
        builder.setView(input)
        builder.setPositiveButton("Send") { _, _ ->
            val email = input.text.toString().trim()
            if (email.isNotEmpty()) {
                auth.sendPasswordResetEmail(email).addOnCompleteListener {
                    Toast.makeText(this, "Reset link sent!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }
}