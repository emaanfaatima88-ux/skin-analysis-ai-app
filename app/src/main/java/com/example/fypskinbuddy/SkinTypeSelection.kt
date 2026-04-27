package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class SkinTypeSelection : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var menuIcon: ImageView

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: ImageView
    private lateinit var cardSearchResults: CardView
    private lateinit var tvSearchResult: TextView
    private lateinit var tvResultsLabel: TextView
    private lateinit var btnCloseResults: ImageView
    private lateinit var layoutLoading: LinearLayout

    // ───── GROQ API SETTINGS ─────
    private val GROQ_API_KEY = "YOUR_GROK_API_KEY_HERE"
    private val GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
    private val TAG = "SkinBuddy"

    private val MAX_RETRIES = 3
    private val RETRY_DELAY_MS = 4000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_skin_type_selection)

        initDrawer()
        initAuth()
        initSearch()
        initSkinTypeCards()
    }

    private fun initDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        menuIcon = findViewById(R.id.ivDrawerMenu)

        menuIcon.setOnClickListener { drawerLayout.openDrawer(navView) }

        navView.setNavigationItemSelectedListener {
            handleDrawerItemClick(it)
            true
        }
    }

    private fun initAuth() {
        auth = FirebaseAuth.getInstance()
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun initSearch() {
        etSearch         = findViewById(R.id.etSearch)
        btnSearch        = findViewById(R.id.btnSearch)
        cardSearchResults = findViewById(R.id.cardSearchResults)
        tvSearchResult   = findViewById(R.id.tvSearchResult)
        tvResultsLabel   = findViewById(R.id.tvResultsLabel)
        btnCloseResults  = findViewById(R.id.btnCloseResults)
        layoutLoading    = findViewById(R.id.layoutLoading)

        btnSearch.setOnClickListener { triggerSearch() }

        etSearch.setOnEditorActionListener { _, actionId, event ->
            val done = actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER)
            if (done) { triggerSearch(); true } else false
        }

        btnCloseResults.setOnClickListener {
            cardSearchResults.visibility = View.GONE
            tvSearchResult.text = ""
            etSearch.text.clear()
        }
    }

    private fun initSkinTypeCards() {
        findViewById<LinearLayout>(R.id.llDrySkin).setOnClickListener {
            startSkinActivity(DrySkinProblem::class.java) }
        findViewById<LinearLayout>(R.id.llOilySkin).setOnClickListener {
            startSkinActivity(OilySkinProblem::class.java) }
        findViewById<LinearLayout>(R.id.llSensitiveSkin).setOnClickListener {
            startSkinActivity(SensitiveSkinProblemSelection::class.java) }
        findViewById<LinearLayout>(R.id.llAcneSkin).setOnClickListener {
            startSkinActivity(AcneSkinProblemActivity::class.java) }
        findViewById<LinearLayout>(R.id.llCombinationSkin).setOnClickListener {
            startSkinActivity(CombinationSkinProblemSelection::class.java) }
        findViewById<LinearLayout>(R.id.llWrinkledSkin).setOnClickListener {
            startSkinActivity(WrinkledSkinProblemSelection::class.java) }
        findViewById<LinearLayout>(R.id.llNormalSkin).setOnClickListener {
            startSkinActivity(NormalSkinProblemSelection::class.java) }
        findViewById<LinearLayout>(R.id.llDehydratedSkin).setOnClickListener {
            Toast.makeText(this, "Dehydrated Skin Selected", Toast.LENGTH_SHORT).show() }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEARCH
    // ─────────────────────────────────────────────────────────────────────────

    private fun triggerSearch() {
        val query = etSearch.text.toString().trim()
        if (query.isEmpty()) {
            Toast.makeText(this, "Enter skin problem", Toast.LENGTH_SHORT).show()
            return
        }

        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(etSearch.windowToken, 0)

        cardSearchResults.visibility = View.VISIBLE
        layoutLoading.visibility     = View.VISIBLE
        tvSearchResult.text          = ""
        tvResultsLabel.text          = "Searching..."

        CoroutineScope(Dispatchers.IO).launch {
            val result = callWithRetry(query)
            withContext(Dispatchers.Main) {
                layoutLoading.visibility = View.GONE
                tvSearchResult.text      = formatResponse(result)
                tvResultsLabel.text      = "🌿 Remedy for \"$query\""
            }
        }
    }

    /**
     * Cleans the raw API response:
     * 1. Strips every markdown symbol (**, *, __, #, ` etc.)
     * 2. Replaces numbered list items with emoji labels
     * 3. Highlights the Avoid section
     * 4. Collapses excessive blank lines
     */
    private fun formatResponse(raw: String): String {
        return raw
            // Strip markdown — order matters: triple before double before single
            .replace(Regex("""\*\*\*(.+?)\*\*\*"""), "$1")
            .replace(Regex("""\*\*(.+?)\*\*"""), "$1")
            .replace(Regex("""\*(.+?)\*"""), "$1")
            .replace(Regex("""_{2}(.+?)_{2}"""), "$1")
            .replace(Regex("""_(.+?)_"""), "$1")
            .replace(Regex("""#{1,6}\s*"""), "")
            .replace(Regex("""`{1,3}[^`]*`{1,3}"""), "")
            // Numbered remedies → emoji labels
            .replace(Regex("""(?m)^\s*1\.\s*"""), "\n🌿 Remedy 1:\n")
            .replace(Regex("""(?m)^\s*2\.\s*"""), "\n🌿 Remedy 2:\n")
            .replace(Regex("""(?m)^\s*3\.\s*"""), "\n🌿 Remedy 3:\n")
            // Avoid section
            .replace(Regex("""(?i)\bAvoid:?\b"""), "\n⚠️ Avoid:")
            // Collapse 3+ newlines into 2
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // API
    // ─────────────────────────────────────────────────────────────────────────

    private suspend fun callWithRetry(query: String): String {
        repeat(MAX_RETRIES) { attempt ->
            try {
                val result = callGroqApi(query)
                if (result.startsWith("__RETRY__")) {
                    delay(RETRY_DELAY_MS)
                    return@repeat
                }
                return result
            } catch (e: Exception) {
                Log.e(TAG, "API error attempt ${attempt + 1}", e)
                if (attempt == MAX_RETRIES - 1) return "Connection failed. Check internet."
                delay(RETRY_DELAY_MS)
            }
        }
        return "Service busy. Try again later."
    }

    private fun callGroqApi(userQuery: String): String {
        val connection = (URL(GROQ_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $GROQ_API_KEY")
            doOutput = true
        }

        // Instruct the model explicitly to return plain text — no markdown
        val prompt = """
You are a skincare expert for an app called SkinBuddy.
IMPORTANT: Reply in plain text only. Do NOT use asterisks, hashtags, bullet symbols, or any markdown formatting whatsoever.

User problem: $userQuery

Use exactly this structure:

Explanation:
(1-2 sentence explanation)

Natural Remedies:
1. (remedy name and instructions)
2. (remedy name and instructions)
3. (remedy name and instructions)

Avoid:
(one thing to avoid)
        """.trimIndent()

        val body = JSONObject().apply {
            put("model", "llama-3.1-8b-instant")
            put("messages", JSONArray().put(
                JSONObject().put("role", "user").put("content", prompt)
            ))
        }

        connection.outputStream.bufferedWriter().use { it.write(body.toString()) }

        val code = connection.responseCode
        Log.d(TAG, "Groq response code: $code")

        if (code == 200) {
            val response = BufferedReader(InputStreamReader(connection.inputStream)).readText()
            return JSONObject(response)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }

        val error = connection.errorStream?.let {
            BufferedReader(InputStreamReader(it)).readText()
        } ?: "Unknown error"
        Log.e(TAG, "Groq error $code: $error")

        return when (code) {
            429  -> "__RETRY__"
            401  -> "Invalid API key."
            else -> "API Error $code. Try again."
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DRAWER / LOGOUT
    // ─────────────────────────────────────────────────────────────────────────

    private fun handleDrawerItemClick(item: MenuItem) {
        drawerLayout.closeDrawers()
        when (item.itemId) {
            R.id.nav_favourites -> startActivity(Intent(this, FavouritesActivity::class.java))
            R.id.nav_chatbot    -> startActivity(Intent(this, IntroActivity::class.java))
            R.id.nav_support    -> startActivity(Intent(this, HelpSupportActivity::class.java))
            R.id.nav_logout     -> showLogoutConfirmationDialog()
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure?")
            .setPositiveButton("Yes") { _, _ -> performLogout() }
            .setNegativeButton("No", null)
            .show()
    }

    private fun performLogout() {
        auth.signOut()
        googleSignInClient.signOut()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun <T : AppCompatActivity> startSkinActivity(activity: Class<T>) {
        startActivity(Intent(this, activity))
    }
}