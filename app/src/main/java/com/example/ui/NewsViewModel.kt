package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

data class CommentItem(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val colors: Int, // index for avatar color
    val message: String,
    val timestamp: String
)

class NewsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NewsDatabase.getDatabase(application)
    private val repository = NewsRepository(database.newsDao())

    // Database flow streams
    val scripts: StateFlow<List<NewsScript>> = repository.allScripts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val sessionLogs: StateFlow<List<LiveSessionLog>> = repository.allSessionLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Channel metadata customization settings
    var channelName by mutableStateOf("BHARAT NEWS")
    var channelAnchors by mutableStateOf("RJ, AK, SP")
    var baseSubscribersCount by mutableStateOf(14200) // Baseline subscribers

    // Gemini script editor states
    var isGeneratingScript by mutableStateOf(false)
    var testApiKeyStatus by mutableStateOf("")
    var generatedScriptResult by mutableStateOf("")
    var lastError by mutableStateOf("")

    // Active live simulation states
    var isLiveOnAir by mutableStateOf(false)
    var liveStreamTitle by mutableStateOf("")
    var selectedStreamScript by mutableStateOf<NewsScript?>(null)
    
    var liveDurationSeconds by mutableStateOf(0L)
    var currentViewersCount by mutableStateOf(0)
    var peakViewersCount by mutableStateOf(0)
    var averageRetentionRate by mutableStateOf(85f)
    var subscribersGainedSession by mutableStateOf(0)
    var likesCountSession by mutableStateOf(0)
    var commentsCountSession by mutableStateOf(0)
    var isMicMuted by mutableStateOf(false)
    var isCameraEnabled by mutableStateOf(true)

    // Interactive Flash Highlights
    var flashAlertMessage by mutableStateOf<String?>(null)

    // Chat items
    var liveCommentsFeed = mutableStateOf<List<CommentItem>>(emptyList())

    // Teleprompter settings
    var teleprompterSpeedWpm by mutableStateOf(120) // WPM scroll
    var teleprompterFontSizeSps by mutableStateOf(24f) // Sp units

    // Active simulator jobs
    private var liveTimerJob: Job? = null
    private var chatGeneratorJob: Job? = null

    init {
        // Pre-populate database with two default templates if empty
        viewModelScope.launch {
            repository.allScripts.collect { list ->
                if (list.isEmpty()) {
                    repository.insertScript(
                        NewsScript(
                            title = "Bharat Ke Naye Kadam",
                            body = "[BANER: DESH KI TARAKKI]\n\n[ANCHOR - SUDHIR]\nNamaskar doston! Bharat News Studio me aapka swagat hai. Aaj hum baat kar rahe hain desh ke naye dynamic space and tech projects ki jo poori duniya me dhoom macha rahe hain.\n\n[REPORTER - ROHIT ON GROUND]\nYes Sudhir, yahan ground zero par logon ka utsah dekhne layak hai. Naye start-ups aur dynamic infrastructure assets ne desh ko ek nayi disha di hai. Log keh rahe hain ki yeh Bharat ka golden era hai.\n\n[ANCHOR]\nAapka dhanyawad Rohit. Doston aapke kya vichar hain? Comment box me zaroor likhein, kya hum sach me world leader ban rahe hain?",
                            category = "POLITICS",
                            language = "Hinglish"
                        )
                    )
                    repository.insertScript(
                        NewsScript(
                            title = "Tech Market Boom in Bharat",
                            body = "[OUTLINE: METRO TECH HUB SHOWCASE]\n\n[ANCHOR 1: RJ]\nHello and welcome. Markets are touching record highs of 85,000 index, catalyzed by an unprecedented tech rush and domestic start-up ecosystems in Chennai, Bengaluru, and Pune.\n\n[ANCHOR 2: AK]\nExactly RJ, global investors are moving billions into local tech setups. Retention of high-skill talent is at an all-time high of 85%. Today, we speak directly with tech leaders about this massive capital migration.",
                            category = "BUSINESS",
                            language = "English"
                        )
                    )
                }
            }
        }
    }

    // --- Script Actions ---
    fun saveScript(title: String, body: String, category: String, language: String) {
        viewModelScope.launch {
            repository.insertScript(
                NewsScript(
                    title = title,
                    body = body,
                    category = category.uppercase(),
                    language = language
                )
            )
        }
    }

    fun requestScriptFromGemini(
        topic: String,
        category: String,
        language: String,
        extraDirectives: String
    ) {
        viewModelScope.launch {
            isGeneratingScript = true
            lastError = ""
            generatedScriptResult = ""
            try {
                val script = GeminiClient.generateNewsScript(
                    topic = topic,
                    category = category,
                    language = language,
                    extraDirectives = extraDirectives
                )
                if (script.startsWith("Error:") || script.startsWith("System Error:")) {
                    lastError = script
                } else {
                    generatedScriptResult = script
                }
            } catch (e: Exception) {
                lastError = "Connection failed: ${e.localizedMessage ?: "Unknown network issue"}"
            } finally {
                isGeneratingScript = false
            }
        }
    }

    fun deleteScript(id: Int) {
        viewModelScope.launch {
            repository.deleteScript(id)
        }
    }

    // --- Live Broadcaster Simulation Core ---
    fun startLiveStream(title: String, newsScript: NewsScript?) {
        if (isLiveOnAir) return
        
        isLiveOnAir = true
        liveStreamTitle = title.ifBlank { "Breaking Live with $channelName" }
        selectedStreamScript = newsScript
        liveDurationSeconds = 0
        currentViewersCount = Random.nextInt(150, 400)
        peakViewersCount = currentViewersCount
        averageRetentionRate = 85.0f
        subscribersGainedSession = 0
        likesCountSession = Random.nextInt(20, 50)
        commentsCountSession = 0
        flashAlertMessage = null
        liveCommentsFeed.value = emptyList()

        // Simulator timing loop
        liveTimerJob = viewModelScope.launch {
            while (isLiveOnAir) {
                delay(1000)
                liveDurationSeconds++

                // Viewers fluctuating based on script category and active talk time
                val viewerInflow = if (newsScript != null) Random.nextInt(-15, 25) else Random.nextInt(-10, 15)
                currentViewersCount = (currentViewersCount + viewerInflow).coerceAtLeast(30)
                if (currentViewersCount > peakViewersCount) {
                    peakViewersCount = currentViewersCount
                }

                // Random gains
                if (liveDurationSeconds % 6 == 0L) {
                    val newSubs = Random.nextInt(1, 4)
                    subscribersGainedSession += newSubs
                    baseSubscribersCount += newSubs
                }
                if (liveDurationSeconds % 4 == 0L) {
                    likesCountSession += Random.nextInt(2, 8)
                }

                // Randomizing retention a bit near 80-92%
                averageRetentionRate = (averageRetentionRate + Random.nextFloat() * 2f - 1f).coerceIn(75f, 95f)
            }
        }

        // Automated, highly realistic interactive comments generator
        chatGeneratorJob = viewModelScope.launch {
            // Seed base comment
            addComment("Bharat News Bot", 0, "🔔 Welcome viewers to BHARAT NEWS LIVE CHAT! Stay respectful in comments.")
            delay(1500)

            val hindiComments = listOf(
                "Kya baat hai! Sahi khabar.",
                "Original network hi hai asli channel 👍",
                "Bharat News on top!",
                "Amazing telecast quality, proud to watch",
                "Pls report local civic issues also!",
                "Anchor RJ is absolutely crushing it today",
                "Love the bold red graphics of the channel!",
                "Breaking news update kab aayega?",
                "Superb anchoring quality, very clear sound",
                "Desh ki sahi awaz! No bias, only facts.",
                "Fake anchors ko shut out karo. Proud of Bharat News Studio!",
                "Hinglish commentary is super conversational",
                "Is this really live? Solid views density!",
                "Very proud of your on ground reporters team."
            )

            val topicSpecificDraftsList = when (newsScript?.category?.uppercase()) {
                "POLITICS" -> listOf(
                    "Sahi mudde uthaye hain aaj anchor ne.",
                    "Ground reality is exactly as reporter told.",
                    "Politicians ko accountability leni hogi.",
                    "Jai Hind! Great insights on government steps.",
                    "Opposition of this bill is completely logical."
                )
                "BUSINESS" -> listOf(
                    "Tech market boom is changing small cities!",
                    "Sensex 90k is inevitable now.",
                    "Pune starts are growing crazy. Investment opportunities!",
                    "Capital migration to local networks is huge.",
                    "Will tech salaries also grow in this boom?"
                )
                "SPORTS" -> listOf(
                    "Performance of Team Bharat is marvelous!",
                    "Naye stadium infra updates btao please.",
                    "Youth athletes show incredible potential.",
                    "Are we bidding for Olympic hosting rights?"
                )
                "ENTERTAINMENT" -> listOf(
                    "True report! Industry trends are changing anyway.",
                    "Original talent is finally getting priority.",
                    "Outstanding segment. Keep it up!",
                    "Box office record breakdown please!"
                )
                else -> hindiComments
            }

            val commentatorsSurnames = listOf(
                "Sharma", "Kumar", "Singh", "Siddiqui", "Mehta", "Patel", "Reddy", "Iyer", "Banerjee", "Joshi", "Verma", "Chawla"
            )
            val commentatorsNames = listOf(
                "Aman", "Rohan", "Priya", "Sunita", "Anis", "Kabir", "Neha", "Vikas", "Siddharth", "Aayush", "Gaurav", "Divya"
            )

            while (isLiveOnAir) {
                // Wait between comments
                val delayTime = Random.nextLong(2000, 5000)
                delay(delayTime)

                val name = "${commentatorsNames.random()} ${commentatorsSurnames.random()}"
                val commentText = if (Random.nextBoolean()) topicSpecificDraftsList.random() else hindiComments.random()
                val colorSeed = Random.nextInt(0, 6)

                addComment(name, colorSeed, commentText)
                commentsCountSession++
            }
        }
    }

    private fun addComment(sender: String, colorSeed: Int, text: String) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val formattedTime = sdf.format(Date())
        val item = CommentItem(sender = sender, colors = colorSeed, message = text, timestamp = formattedTime)
        liveCommentsFeed.value = (listOf(item) + liveCommentsFeed.value).take(40) // Limit display buffer to last 40 comments
    }

    // Trigger explicit Breaking Flash Headline alerting live viewers
    fun triggerLiveFlashAlert(headline: String) {
        if (!isLiveOnAir) return
        flashAlertMessage = headline.uppercase()
        viewModelScope.launch {
            addComment("🚨 BREAKING FLASH", 1, "Alerting: $headline")
            likesCountSession += Random.nextInt(40, 100) // Huge visual spike!
            currentViewersCount += Random.nextInt(35, 90) // Viewers surge
            delay(8000)
            if (flashAlertMessage == headline.uppercase()) {
                flashAlertMessage = null
            }
        }
    }

    fun endLiveStream() {
        if (!isLiveOnAir) return
        isLiveOnAir = false
        liveTimerJob?.cancel()
        chatGeneratorJob?.cancel()

        // Create log record
        val duration = liveDurationSeconds.toInt()
        val finalizedLog = LiveSessionLog(
            title = liveStreamTitle,
            durationSeconds = duration,
            peakViewers = peakViewersCount,
            avgRetention = averageRetentionRate,
            subscribersGained = subscribersGainedSession,
            likesCount = likesCountSession,
            commentsCount = commentsCountSession
        )

        // Save log persistently to Room Database
        viewModelScope.launch {
            repository.insertSessionLog(finalizedLog)
        }
    }

    fun deleteSessionLog(id: Int) {
        viewModelScope.launch {
            repository.deleteSessionLog(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        liveTimerJob?.cancel()
        chatGeneratorJob?.cancel()
    }
}
