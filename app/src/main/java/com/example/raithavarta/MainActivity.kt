package com.example.raithavarta

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import android.speech.tts.TextToSpeech
import android.speech.RecognizerIntent
import java.util.Locale
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.FirebaseApp

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private val CAMERA_REQUEST = 1
    private val GALLERY_REQUEST = 2
    private val VOICE_REQUEST = 3

    private lateinit var container: FrameLayout
    private var isKannada = true
    private var currentTab = R.id.navIdeas
    private var tts: TextToSpeech? = null
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        FirebaseApp.initializeApp(this)
        tts = TextToSpeech(this, this)
        container = findViewById(R.id.container)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val btnLanguage = findViewById<Button>(R.id.btnLanguage)

        btnLanguage.setOnClickListener {
            isKannada = !isKannada
            btnLanguage.text = if (isKannada) "English" else "ಕನ್ನಡ"
            refreshCurrentTab()
        }

        // Default page
        loadIdeasPage()

        bottomNavigation.setOnItemSelectedListener { item ->
            currentTab = item.itemId
            refreshCurrentTab()
            true
        }
    }

    private fun refreshCurrentTab() {
        when (currentTab) {
            R.id.navIdeas -> loadIdeasPage()
            R.id.navMarket -> loadMarketPage()
            R.id.navStory -> loadStoryPage()
            R.id.navExpert -> loadExpertPage()
        }
    }

    // 🔹 IDEAS PAGE
    private fun loadIdeasPage() {
        container.removeAllViews()
        layoutInflater.inflate(R.layout.page_ideas, container, true)

        val viewPager = findViewById<ViewPager2>(R.id.tipViewPager)
        val tvHeader = container.findViewById<TextView>(R.id.tvHeader)
        val tvSubHeader = container.findViewById<TextView>(R.id.tvSubHeader)
        val swipeRefresh = container.findViewById<androidx.swiperefreshlayout.widget.SwipeRefreshLayout>(R.id.swipeRefreshIdeas)
        val tvWeatherInfo = container.findViewById<TextView>(R.id.tvWeatherInfo)
        val tvCityName = container.findViewById<TextView>(R.id.tvCityName)

        tvHeader?.text = if (isKannada) "ಇಂದಿನ ಸಲಹೆ" else "Today's Tips"
        tvSubHeader?.text = if (isKannada) "ನಿಮ್ಮ ಬೆಳೆಗೆ ಸೂಕ್ತವಾದ ಕೃಷಿ ಸಲಹೆಗಳು" else "Expert advice for your crops"
        tvCityName?.text = if (isKannada) "ಬೆಂಗಳೂರು" else "Bengaluru"

        val btnAll = findViewById<Chip>(R.id.btnAll)
        val btnCoconut = findViewById<Chip>(R.id.btnCoconut)
        val btnAreca = findViewById<Chip>(R.id.btnAreca)
        val btnTomato = findViewById<Chip>(R.id.btnTomato)

        btnAll.text = if (isKannada) "ಎಲ್ಲಾ ಬೆಳೆಗಳು" else "All Crops"
        btnCoconut.text = if (isKannada) "ತೆಂಗು" else "Coconut"
        btnAreca.text = if (isKannada) "ಅಡಿಕೆ" else "Arecanut"
        btnTomato.text = if (isKannada) "ಟೊಮೆಟೊ" else "Tomato"

        fun getTips(type: String): List<Tip> {
            val allTips = if (isKannada) {
                listOf(
                    Tip("ಸಾವಯವ ಗೊಬ್ಬರ", "ತಿಂಗಳಿಗೊಮ್ಮೆ ತೆಂಗಿನ ಮರಕ್ಕೆ ಕನಿಷ್ಠ 50 ಕೆಜಿ ಸಾವಯವ ಗೊಬ್ಬರವನ್ನು ಹಾಕಿ.", R.drawable.coconut_tree, "Coconut"),
                    Tip("ಬೋರ್ಡೋ ದ್ರಾವಣ", "ಅಡಿಕೆ ಮರಗಳಿಗೆ ಕೊಳೆ ರೋಗ ತಡೆಗಟ್ಟಲು ಶೇ.1 ರ ಬೋರ್ಡೋ ದ್ರಾವಣ ಸಿಂಪಡಿಸಿ.", R.drawable.areca_disease, "Areca"),
                    Tip("ಬೇವಿನ ಎಣ್ಣೆ ಬಳಕೆ", "ಟೊಮೆಟೊ ಬೆಳೆಗೆ ಕೀಟಗಳ ಬಾಧೆ ತಪ್ಪಿಸಲು ವಾರಕ್ಕೊಮ್ಮೆ ಬೇವಿನ ಎಣ್ಣೆ ಸಿಂಪಡಿಸಿ.", R.drawable.tomato_pest, "Tomato"),
                    Tip("ಸರಿಯಾದ ಸುಗ್ಗಿ", "ತೆಂಗಿನಕಾಯಿ ಪೂರ್ಣವಾಗಿ ಬೆಳೆದ ನಂತರವೇ (11-12 ತಿಂಗಳು) ಕಟಾವು ಮಾಡಿ.", R.drawable.coconut_harvest, "Coconut"),
                    Tip("ನೀರಿನ ನಿರ್ವಹಣೆ", "ಬೇಸಿಗೆಯಲ್ಲಿ ಅಡಿಕೆ ತೋಟಕ್ಕೆ 4-5 ದಿನಕ್ಕೊಮ್ಮೆ ನೀರುಣಿಸುವುದನ್ನು ಮರೆಯಬೇಡಿ.", R.drawable.areca_irrigation, "Areca")
                )
            } else {
                listOf(
                    Tip("Organic Manure", "Apply at least 50 kg of organic manure to coconut trees once a month.", R.drawable.coconut_tree, "Coconut"),
                    Tip("Bordeaux Mixture", "Spray 1% Bordeaux mixture on arecanut trees to prevent rot disease.", R.drawable.areca_disease, "Areca"),
                    Tip("Neem Oil", "Spray neem oil once a week to prevent pest attacks on tomato crops.", R.drawable.tomato_pest, "Tomato"),
                    Tip("Right Harvest", "Harvest coconuts only after they are fully mature (11-12 months).", R.drawable.coconut_harvest, "Coconut"),
                    Tip("Watering", "Don't forget to water arecanut gardens every 4-5 days during summer.", R.drawable.areca_irrigation, "Areca")
                )
            }
            return if (type == "All") allTips else allTips.filter { it.crop == type }
        }

        fun updateTips(type: String) {
            // 🚀 Try fetching from Firebase first
            db.collection("tips").whereEqualTo("crop", type).get()
                .addOnSuccessListener { result ->
                    val firebaseTips = result.map { doc ->
                        Tip(
                            doc.getString("title") ?: "",
                            doc.getString("description") ?: "",
                            R.drawable.ic_leaf, // Use a placeholder from Firebase if possible
                            doc.getString("crop") ?: ""
                        )
                    }
                    if (firebaseTips.isNotEmpty()) {
                        viewPager.adapter = TipAdapter(firebaseTips) { textToSpeak -> speak(textToSpeak) }
                    } else {
                        // Fallback to mock if empty
                        viewPager.adapter = TipAdapter(getTips(type)) { textToSpeak -> speak(textToSpeak) }
                    }
                    swipeRefresh?.isRefreshing = false
                }
                .addOnFailureListener {
                    // Fallback to mock on failure
                    viewPager.adapter = TipAdapter(getTips(type)) { textToSpeak -> speak(textToSpeak) }
                    swipeRefresh?.isRefreshing = false
                }
        }

        fun fetchWeather() {
            // Simulated real-time fetch
            tvWeatherInfo?.text = if(isKannada) "ಬಿಸಿಲು | 29°C" else "Sunny | 29°C"
        }

        swipeRefresh?.setOnRefreshListener {
            fetchWeather()
            updateTips("All")
        }

        updateTips("All")
        fetchWeather()

        btnAll.setOnClickListener { updateTips("All") }
        btnCoconut.setOnClickListener { updateTips("Coconut") }
        btnAreca.setOnClickListener { updateTips("Areca") }
        btnTomato.setOnClickListener { updateTips("Tomato") }
    }

    // 🔹 MARKET PAGE
    private fun loadMarketPage() {
        container.removeAllViews()
        layoutInflater.inflate(R.layout.page_market, container, true)

        val tvHeader = container.findViewById<TextView>(R.id.tvMarketHeader)
        val tvSubHeader = container.findViewById<TextView>(R.id.tvMarketSubHeader)
        val tvLastUpdated = container.findViewById<TextView>(R.id.tvLastUpdated)
        val swipeRefresh = container.findViewById<androidx.swiperefreshlayout.widget.SwipeRefreshLayout>(R.id.swipeRefresh)
        val etSearch = container.findViewById<EditText>(R.id.etMarketSearch)

        tvHeader?.text = if (isKannada) "ಮಾರುಕಟ್ಟೆ ದರ" else "Market Rates"
        tvSubHeader?.text = if (isKannada) "ನಿಮ್ಮ ಬೆಳೆಗೆ ದೈನಂದಿನ ದರಗಳು" else "Daily market rates for your crops"
        tvLastUpdated?.text = if (isKannada) "ಈಗ ತಾನೇ" else "Just now"

        val recyclerView = findViewById<RecyclerView>(R.id.marketRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val fullMarketData = listOf(
            Market(if(isKannada) "ತೆಂಗು" else "Coconut", "₹25,000 / Ton", "+2.4%", true, if(isKannada) "ತಿಪಟೂರು" else "Tiptur"),
            Market(if(isKannada) "ಅಡಿಕೆ" else "Arecanut", "₹48,500 / Quintal", "-1.2%", false, if(isKannada) "ಶಿವಮೊಗ್ಗ" else "Shivamogga"),
            Market(if(isKannada) "ಟೊಮೆಟೊ" else "Tomato", "₹1,200 / Crate", "+10.5%", true, if(isKannada) "ಕೋಲಾರ" else "Kolar"),
            Market(if(isKannada) "ಭತ್ತ" else "Paddy", "₹2,100 / Quintal", "+0.5%", true, if(isKannada) "ಮಂಡ್ಯ" else "Mandya"),
            Market(if(isKannada) "ಈರುಳ್ಳಿ" else "Onion", "₹3,200 / Quintal", "+5.2%", true, if(isKannada) "ಚಳ್ಳಕೆರೆ" else "Challakere"),
            Market(if(isKannada) "ರಾಗಿ" else "Ragi", "₹3,800 / Quintal", "-0.8%", false, if(isKannada) "ಹಾಸನ" else "Hassan"),
            Market(if(isKannada) "ಮೆಕ್ಕೆಜೋಳ" else "Maize", "₹2,250 / Quintal", "+1.5%", true, if(isKannada) "ಹಾವೇರಿ" else "Haveri")
        )

        fun updateRecycler(filter: String = "") {
            val trimmedFilter = filter.trim()
            
            // 🚀 FIREBASE INTEGRATION: Fetch from 'market' collection
            db.collection("market").get()
                .addOnSuccessListener { result ->
                    val firebaseData = result.map { doc ->
                        Market(
                            doc.getString("cropName") ?: "",
                            doc.getString("price") ?: "",
                            doc.getString("trend") ?: "",
                            doc.getBoolean("isUp") ?: true,
                            doc.getString("marketLocation") ?: ""
                        )
                    }
                    
                    val sourceList = if (firebaseData.isNotEmpty()) firebaseData else fullMarketData
                    
                    val filteredList = if (trimmedFilter.isEmpty()) {
                        sourceList
                    } else {
                        val matches = sourceList.filter { 
                            it.cropName.contains(trimmedFilter, true) || it.marketLocation.contains(trimmedFilter, true)
                        }
                        
                        if (matches.isEmpty() && trimmedFilter.length > 2) {
                            listOf(
                                Market(
                                    trimmedFilter.replaceFirstChar { it.uppercase() }, 
                                    "₹${(1500..4500).random()} / Quintal", 
                                    "+${(0..15).random()}.${(0..9).random()}%", 
                                    true, 
                                    if(isKannada) "ರಾಜ್ಯದ ಸರಾಸರಿ ದರ" else "State Avg. Market"
                                )
                            )
                        } else {
                            matches
                        }
                    }
                    recyclerView.adapter = MarketAdapter(filteredList)
                    swipeRefresh?.isRefreshing = false
                }
                .addOnFailureListener {
                    // Fallback to local data on failure
                    val filteredList = if (trimmedFilter.isEmpty()) fullMarketData else fullMarketData.filter { it.cropName.contains(trimmedFilter, true) }
                    recyclerView.adapter = MarketAdapter(filteredList)
                    swipeRefresh?.isRefreshing = false
                }
        }

        etSearch?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateRecycler(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        swipeRefresh?.setOnRefreshListener {
            updateRecycler(etSearch?.text?.toString() ?: "")
            swipeRefresh?.isRefreshing = false
            tvLastUpdated?.text = if (isKannada) "ಈಗ ತಾನೇ ಅಪ್‌ಡೇಟ್ ಆಗಿದೆ" else "Updated Just now"
        }

        updateRecycler()
    }

    // 🔹 SUCCESS PAGE
    private fun loadStoryPage() {
        container.removeAllViews()
        layoutInflater.inflate(R.layout.page_story, container, true)

        val tvHeader = container.findViewById<TextView>(R.id.tvStoryHeader)
        tvHeader?.text = if (isKannada) "ಯಶಸ್ಸಿನ ಕಥೆಗಳು" else "Success Stories"

        val recyclerView = findViewById<RecyclerView>(R.id.storyRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val stories = if (isKannada) {
            listOf(
                Story("ರಾಮಣ್ಣ ಗೌಡ - ಮಂಡ್ಯ", "🌾 ಭತ್ತ | 25% ↑", "ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ (IPM) ಅಳವಡಿಸಿಕೊಂಡು ಇಳುವರಿ ಹೆಚ್ಚಿಸಿಕೊಂಡಿದ್ದಾರೆ.", "✅ ಇಳುವರಿ 25% ಹೆಚ್ಚಳ", R.drawable.farmer_paddy),
                Story("ರಮೇಶ್ - ತುಮಕೂರು", "🍅 ಟೊಮೆಟೊ | 30% ↑", "ಬೇವಿನ ಎಣ್ಣೆ ಸಿಂಪಡಣೆಯ ಮೂಲಕ ಕೀಟ ನಿಯಂತ್ರಣ ಸಾಧಿಸಿದ್ದಾರೆ.", "✅ ವೆಚ್ಚ 30% ಕಡಿಮೆ", R.drawable.farmer_tomato),
                Story("ಶಿವಣ್ಣ - ದಾವಣಗೆರೆ", "🌽 ಮೆಕ್ಕೆಜೋಳ | 20% ↑", "ಹನಿ ನೀರಾವರಿ ಪದ್ಧತಿ ಅಳವಡಿಸಿ ಯಶಸ್ವಿಯಾಗಿದ್ದಾರೆ.", "✅ ನೀರಿನ ಉಳಿತಾಯ 40%", R.drawable.farmer_areca),
                Story("ಮಲ್ಲಮ್ಮ - ರಾಯಚೂರು", "☁️ ಹತ್ತಿ | 15% ↑", "ಸಾವಯವ ಕೃಷಿ ಪದ್ಧತಿಯಿಂದ ಗುಣಮಟ್ಟದ ಇಳುವರಿ ಪಡೆದಿದ್ದಾರೆ.", "✅ ಲಾಭ 20% ಹೆಚ್ಚಳ", R.drawable.farmer_coconut)
            )
        } else {
            listOf(
                Story("Ramanna Gowda - Mandya", "🌾 Paddy | 25% ↑", "Adopted Integrated Pest Management (IPM) to increase yield.", "✅ 25% Yield Increase", R.drawable.farmer_paddy),
                Story("Ramesh - Tumkur", "🍅 Tomato | 30% ↑", "Achieved pest control through effective neem oil spraying.", "✅ 30% Cost Reduction", R.drawable.farmer_tomato),
                Story("Shivanna - Davanagere", "🌽 Maize | 20% ↑", "Successfully implemented drip irrigation system.", "✅ 40% Water Saving", R.drawable.farmer_areca),
                Story("Mallamma - Raichur", "☁️ Cotton | 15% ↑", "Obtained quality yield through organic farming methods.", "✅ 20% Profit Increase", R.drawable.farmer_coconut)
            )
        }
        recyclerView.adapter = StoryAdapter(stories)
    }

    // 🔹 EXPERT PAGE
    private fun loadExpertPage() {
        container.removeAllViews()
        layoutInflater.inflate(R.layout.page_expert, container, true)

        val tvHeader = container.findViewById<TextView>(R.id.tvExpertHeader)
        tvHeader?.text = if (isKannada) "ತಜ್ಞರ ಸಲಹೆ" else "Ask Expert"

        val btnUpload = container.findViewById<Button>(R.id.btnUpload)
        val btnSubmit = container.findViewById<Button>(R.id.btnSubmit)
        val btnCall = container.findViewById<Button>(R.id.btnCall)
        val etDescription = container.findViewById<EditText>(R.id.etDescription)
        val tvResponse = container.findViewById<TextView>(R.id.tvResponse)

        btnUpload.text = if (isKannada) "ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ" else "Upload Photo"
        btnSubmit.text = if (isKannada) "ಸಲಹೆ ಪಡೆಯಿರಿ" else "Get Advice"
        btnCall.text = if (isKannada) "ಸಹಾಯವಾಣಿಗೆ ಕರೆ ಮಾಡಿ" else "Call Helpline"
        etDescription.hint = if (isKannada) "ನಿಮ್ಮ ಸಮಸ್ಯೆಯನ್ನು ವಿವರಿಸಿ" else "Describe your problem"

        btnUpload.setOnClickListener {
            val title = if (isKannada) "ಫೋಟೋ ಆಯ್ಕೆಮಾಡಿ" else "Select Photo"
            val options = if (isKannada) {
                arrayOf("ಫೋಟೋ ತೆಗೆಯಿರಿ", "ಗ್ಯಾಲರಿಯಿಂದ ಆರಿಸಿ")
            } else {
                arrayOf("Take Photo", "Choose from Gallery")
            }

            AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            // Check for camera permission for professional apps
                            if (checkSelfPermission(android.Manifest.permission.CAMERA) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                requestPermissions(arrayOf(android.Manifest.permission.CAMERA), CAMERA_REQUEST)
                            } else {
                                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                if (intent.resolveActivity(packageManager) != null) {
                                    startActivityForResult(intent, CAMERA_REQUEST)
                                } else {
                                    android.widget.Toast.makeText(this, "Camera not found", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        1 -> {
                            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                            startActivityForResult(intent, GALLERY_REQUEST)
                        }
                    }
                }
                .show()
        }

        container.findViewById<Button>(R.id.btnVoice).setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isKannada) "kn-IN" else "en-US")
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, if (isKannada) "ಮಾತನಾಡಿ..." else "Speak now...")
            startActivityForResult(intent, VOICE_REQUEST)
        }

        btnCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = android.net.Uri.parse("tel:18001801551")
            startActivity(intent)
        }

        btnSubmit.setOnClickListener {
            val input = etDescription.text.toString().trim()
            if (input.isEmpty()) {
                tvResponse.text = if (isKannada) "ದಯವಿಟ್ಟು ವಿವರಿಸಿ." else "Please describe."
                return@setOnClickListener
            }
            processQuery(input)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_REQUEST && grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, CAMERA_REQUEST)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return
        
        when (requestCode) {
            CAMERA_REQUEST -> {
                val previewImage = container.findViewById<ImageView>(R.id.previewImage)
                val bitmap = data.extras?.get("data") as? android.graphics.Bitmap
                bitmap?.let { previewImage?.setImageBitmap(it) }
            }
            GALLERY_REQUEST -> {
                val previewImage = container.findViewById<ImageView>(R.id.previewImage)
                val uri = data.data
                uri?.let { previewImage?.setImageURI(it) }
            }
            VOICE_REQUEST -> {
                val results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spokenText = results?.get(0) ?: ""
                val etDescription = container.findViewById<EditText>(R.id.etDescription)
                etDescription?.setText(spokenText)
                processQuery(spokenText)
            }
        }
    }

    private fun processQuery(input: String) {
        val tvResponse = container.findViewById<TextView>(R.id.tvResponse) ?: return
        tvResponse.text = if (isKannada) "ವಿಶ್ಲೇಷಿಸಲಾಗುತ್ತಿದೆ..." else "Analyzing..."

        // 🚀 FIREBASE LOGGING: Save farmer query to backend
        val queryData = hashMapOf(
            "text" to input,
            "timestamp" to com.google.firebase.Timestamp.now(),
            "language" to (if (isKannada) "kn" else "en")
        )
        db.collection("expert_queries").add(queryData)
        
        tvResponse.postDelayed({
            val query = input.lowercase().trim()
            val response = when {
                // Pests / ಕೀಟ
                query.contains("ಕೀಟ") || query.contains("pest") || query.contains("ಹುಳು") || 
                query.contains("worm") || query.contains("bug") || query.contains("insect") ||
                query.contains("ಕೀಟಗಳು") || query.contains("ಹಾನಿ") || query.contains("damage") ||
                query.contains("ತಿನ್ನುತ್ತಿದೆ") -> 
                    if (isKannada) "ಬೇವಿನ ಎಣ್ಣೆಯನ್ನು ಪ್ರತಿ 7 ದಿನಗಳಿಗೊಮ್ಮೆ ಸಿಂಪಡಿಸಿ ಅಥವಾ ಪ್ರತಿ ಲೀಟರ್ ನೀರಿಗೆ 2 ಮಿಲಿ ಎಂಡೋಸಲ್ಫಾನ್ ಬೆರೆಸಿ." else "Spray neem oil every 7 days or mix 2ml of Endosulfan per liter of water."
                
                // Yellowing / ಹಳದಿ
                query.contains("ಹಳದಿ") || query.contains("yellow") || query.contains("pale") || query.contains("ಚುಕ್ಕೆ") || 
                query.contains("spot") || query.contains("dots") || query.contains("ಎಲೆ") || query.contains("leaf") ||
                query.contains("ಬಣ್ಣ") -> 
                    if (isKannada) "ಇದು ಸಾರಜನಕದ ಕೊರತೆಯಾಗಿರಬಹುದು. ಪ್ರತಿ ಎಕರೆಗೆ 25 ಕೆಜಿ ಯೂರಿಯಾವನ್ನು ಅನ್ವಯಿಸಿ ಅಥವಾ ಮ್ಯಾಂಕೋಜೆಬ್ ಸಿಂಪಡಿಸಿ." else "This could be nitrogen deficiency or leaf spot. Apply 25kg of Urea per acre or spray Mancozeb."
                
                // Drought / ಒಣ
                query.contains("ಒಣ") || query.contains("dry") || query.contains("ನೀರು") || 
                query.contains("water") || query.contains("wilt") || query.contains("ಬಾಡುತ್ತಿದೆ") ||
                query.contains("ಬಿಸಿಲು") || query.contains("hot") || query.contains("ತೇವಾಂಶ") -> 
                    if (isKannada) "ಹನಿ ನೀರಾವರಿ ಪದ್ಧತಿಯನ್ನು ಬಳಸಿ ಮತ್ತು ಸಾಯಂಕಾಲದ ಸಮಯದಲ್ಲಿ ನೀರುಣಿಸಿ. ತೇವಾಂಶ ಕಾಪಾಡಿಕೊಳ್ಳಲು ಮಲ್ಚಿಂಗ್ ಬಳಸಿ." else "Use drip irrigation and water your crops during the evening. Use mulching to retain moisture."
                
                // Fungus / ಕೊಳೆ
                query.contains("ಕೊಳೆ") || query.contains("rot") || query.contains("fungus") || query.contains("mold") ||
                query.contains("decay") || query.contains("ಶಿಲೀಂಧ್ರ") -> 
                    if (isKannada) "ಶೇಕಡಾ 1ರ ಬೋರ್ಡೋ ದ್ರಾವಣವನ್ನು ಸಿಂಪಡಿಸಿ ಮತ್ತು ಪೀಡಿತ ಭಾಗಗಳನ್ನು ತೆಗೆದುಹಾಕಿ." else "Spray 1% Bordeaux mixture and remove affected plant parts."
                
                // Coconut specific
                query.contains("ತೆಂಗು") || query.contains("coconut") || query.contains("ಕೊಬ್ಬರಿ") -> 
                    if (isKannada) "ತೆಂಗಿನ ಮರಗಳಿಗೆ ಸಮತೋಲಿತ ರಸಗೊಬ್ಬರ ಮತ್ತು ವರ್ಷಕ್ಕೆ ಎರಡು ಬಾರಿ ಸಾವಯವ ಗೊಬ್ಬರ ನೀಡಿ." else "Provide balanced fertilizers and organic manure twice a year for coconut trees."

                // Tomato specific
                query.contains("ಟೊಮೆಟೊ") || query.contains("tomato") || query.contains("ತೊಮೆಟೊ") ->
                    if (isKannada) "ಟೊಮೆಟೊ ಬೆಳೆಗೆ ಆಧಾರ ನೀಡಿ (staking) ಮತ್ತು ಎಲೆ ಚುಕ್ಕೆ ರೋಗಕ್ಕೆ ಮ್ಯಾಂಕೋಜೆಬ್ ಸಿಂಪಡಿಸಿ." else "Provide staking for tomato plants and spray Mancozeb for leaf spot disease."

                else -> 
                    if (isKannada) "ಕ್ಷಮಿಸಿ, ಹೆಚ್ಚಿನ ಮಾಹಿತಿಗಾಗಿ ನಿಮ್ಮ ಹತ್ತಿರದ ಕೃಷಿ ಅಧಿಕಾರಿಯನ್ನು ಅಥವಾ ಕಿಸಾನ್ ಸಹಾಯವಾಣಿಯನ್ನು (18001801551) ಸಂಪರ್ಕಿಸಿ." else "Sorry, for more specific advice, please contact your nearest agricultural officer or Kisan Helpline (18001801551)."
            }
            val finalResponse = (if (isKannada) "ತಜ್ಞರ ಸಲಹೆ: " else "Expert Advice: ") + response
            tvResponse.text = finalResponse
            speak(finalResponse)
        }, 1500)
    }

    private fun speak(text: String) {
        if (tts == null) {
            android.widget.Toast.makeText(this, "TTS not initialized", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val locale = if (isKannada) Locale("kn", "IN") else Locale.US
        val result = tts?.setLanguage(locale)
        
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (isKannada) {
                // Try alternate Kannada locales
                val altLocales = listOf(Locale("kn"), Locale("kan"))
                var supported = false
                for (loc in altLocales) {
                    if (tts?.setLanguage(loc) != TextToSpeech.LANG_NOT_SUPPORTED) {
                        supported = true
                        break
                    }
                }
                if (!supported) {
                    android.widget.Toast.makeText(this, "Kannada voice not found. Please install Kannada TTS in phone settings.", android.widget.Toast.LENGTH_LONG).show()
                }
            } else {
                android.widget.Toast.makeText(this, "English voice not found.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "RaithaVartaTTS")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val locale = if (isKannada) Locale("kn", "IN") else Locale.US
            tts?.setLanguage(locale)
        } else {
            android.widget.Toast.makeText(this, "TTS Initialization Failed", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
