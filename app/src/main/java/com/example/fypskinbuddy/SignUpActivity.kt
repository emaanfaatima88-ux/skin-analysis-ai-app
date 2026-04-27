package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivitySignUpBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

class SignUpActivity : AppCompatActivity() {

    private val TAG = "SignUpActivity"
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    // Phone Auth Variables
    private var verificationId: String? = null
    private lateinit var resendToken: PhoneAuthProvider.ForceResendingToken

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Use View Binding to avoid "Unresolved reference" errors
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        playEntryAnimation()

        // --- Configure Google Sign-In ---
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)!!
                    firebaseAuthWithCredential(GoogleAuthProvider.getCredential(account.idToken, null))
                } catch (e: ApiException) {
                    Toast.makeText(this, "Google Sign Up Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // --- Click Listeners ---
        binding.btnSignup.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            performEmailSignUp()
        }

        binding.iconGoogle.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }

        binding.iconPhone.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            showPhoneNumberDialog()
        }

        binding.textLoginPrompt.setOnClickListener { finish() }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun performEmailSignUp() {
        val name = binding.editTextName.text.toString().trim()
        val email = binding.editTextEmail.text.toString().trim()
        val password = binding.editTextPassword.text.toString().trim()
        val confirmPassword = binding.editTextConfirmPassword.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                saveUserDataAndRedirect(result.user!!, name)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Signup failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // --- PHONE AUTH LOGIC ---

    private fun showPhoneNumberDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Phone Sign Up")
        builder.setMessage("Enter number with country code (e.g. +92...)")

        val input = EditText(this)
        input.hint = "+923XXXXXXXXX"
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        input.layoutParams = lp
        builder.setView(input)

        builder.setPositiveButton("Send OTP") { _, _ ->
            val number = input.text.toString().trim()
            if (number.isNotEmpty()) startPhoneNumberVerification(number)
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun startPhoneNumberVerification(phoneNumber: String) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(phoneCallbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private val phoneCallbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            firebaseAuthWithCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Toast.makeText(this@SignUpActivity, e.message, Toast.LENGTH_LONG).show()
        }

        override fun onCodeSent(verId: String, token: PhoneAuthProvider.ForceResendingToken) {
            verificationId = verId
            resendToken = token
            showOTPDialog()
        }
    }

    private fun showOTPDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Verify OTP")
        val input = EditText(this)
        input.hint = "123456"
        builder.setView(input)

        builder.setPositiveButton("Verify") { _, _ ->
            val code = input.text.toString().trim()
            if (code.isNotEmpty() && verificationId != null) {
                val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
                firebaseAuthWithCredential(credential)
            }
        }
        builder.show()
    }

    private fun firebaseAuthWithCredential(credential: AuthCredential) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                // For social/phone login, pass null as name to use default or provider name
                saveUserDataAndRedirect(result.user!!, null)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Authentication failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveUserDataAndRedirect(user: FirebaseUser, manualName: String?) {
        val userId = user.uid
        val nameToSave = manualName ?: user.displayName ?: "SkinBuddy User"
        val emailToSave = user.email ?: user.phoneNumber ?: ""

        db.collection("users").document(userId).get().addOnSuccessListener { document ->
            if (!document.exists()) {
                val userData = hashMapOf(
                    "name" to nameToSave,
                    "email" to emailToSave,
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("users").document(userId).set(userData)
            }
            startActivity(Intent(this, SkinTypeSelection::class.java))
            finish()
        }
    }

    private fun playEntryAnimation() {
        binding.card.translationY = 1200f
        binding.card.alpha = 0f
        binding.appLogo.alpha = 0f
        binding.slogan.alpha = 0f

        binding.card.animate().translationY(0f).alpha(1f).setDuration(1200).setInterpolator(OvershootInterpolator(0.8f)).setStartDelay(200).start()
        binding.appLogo.animate().alpha(1f).setDuration(800).setStartDelay(500).start()
        binding.slogan.animate().alpha(1f).setDuration(800).setStartDelay(700).start()
    }
}