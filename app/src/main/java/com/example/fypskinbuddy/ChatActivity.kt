package com.example.fypskinbuddy

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fypskinbuddy.databinding.ActivityChatBinding
import com.example.fypskinbuddy.ml.SkinModel
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.label.TensorLabel
import androidx.activity.result.contract.ActivityResultContracts

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private var detectedCondition: String = "None"
    private lateinit var labels: List<String>
    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = "YOUR_API_KEY",
        systemInstruction = content {
            text("You are SkinBuddy AI. Suggest natural, safe remedies for skin issues. Be concise.")
        }
    )

    // Gallery Image Picker
    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val bitmap = uriToBitmap(it)
                bitmap?.let { b ->
                    binding.imgPreview.setImageBitmap(b)
                    analyzeImage(b)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        chatAdapter = ChatAdapter(chatMessages)
        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = chatAdapter

        try {
            labels = FileUtil.loadLabels(this, "labels.txt")
        } catch (e: Exception) {
            Log.e("ChatActivity", "Labels Error: ${e.message}")
        }

        // Upload Button → Opens Gallery
        binding.btnUpload.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSend.setOnClickListener {
            val query = binding.editQuery.text.toString().trim()
            if (query.isNotEmpty()) {
                addMessage(query, true)
                askGemini(query)
                binding.editQuery.text.clear()
            }
        }

        binding.btnClear.setOnClickListener { resetApp() }

        addMessage("Hello! Upload a photo and I will suggest natural remedies.", false)
    }

    // Convert Gallery Uri to Bitmap
    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, true)
            } else {
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        } catch (e: Exception) {
            Log.e("ChatActivity", "Bitmap conversion error: ${e.message}")
            null
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        chatMessages.add(ChatMessage(text, isUser))
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        binding.rvChat.scrollToPosition(chatMessages.size - 1)
    }

    private fun askGemini(query: String) {
        if (detectedCondition == "None") {
            addMessage("Please scan skin first.", false)
            return
        }

        MainScope().launch {
            val thinkingIndex = chatMessages.size
            addMessage("Thinking...", false)

            try {
                val response =
                    generativeModel.generateContent("Condition: $detectedCondition. User: $query")

                val botResponse =
                    response.text ?: "I'm not sure how to help with that."

                chatMessages[thinkingIndex] = ChatMessage(botResponse, false)
                chatAdapter.notifyItemChanged(thinkingIndex)
                binding.rvChat.scrollToPosition(chatMessages.size - 1)

            } catch (e: Exception) {

                chatMessages[thinkingIndex] =
                    ChatMessage("Error: ${e.localizedMessage}", false)
                chatAdapter.notifyItemChanged(thinkingIndex)
            }
        }
    }

    private fun analyzeImage(bitmap: Bitmap) {
        try {
            val model = SkinModel.newInstance(this)

            val resized = Bitmap.createScaledBitmap(bitmap, 224, 224, true)

            val tensorImage = TensorImage(DataType.FLOAT32)
            tensorImage.load(resized)

            val outputs = model.process(tensorImage.tensorBuffer)

            val labeledProbability =
                TensorLabel(labels, outputs.outputFeature0AsTensorBuffer)
                    .mapWithFloatValue

            val topResult = labeledProbability.maxByOrNull { it.value }

            detectedCondition = topResult?.key ?: "Unknown"
            val confidence = (topResult?.value ?: 0f) * 100

            binding.txtDetection.text =
                "Detection: $detectedCondition (${String.format("%.1f", confidence)}%)"

            addMessage(
                "I've detected $detectedCondition. Ask me for a natural remedy!",
                false
            )

            model.close()

        } catch (e: Exception) {
            binding.txtDetection.text = "Analysis Error"
        }
    }

    private fun resetApp() {
        detectedCondition = "None"
        binding.imgPreview.setImageBitmap(null)
        binding.txtDetection.text = "Detection: Waiting..."

        chatMessages.clear()
        chatAdapter.notifyDataSetChanged()

        addMessage(
            "Hello! Upload a photo and I will suggest natural remedies.",
            false
        )
    }
}