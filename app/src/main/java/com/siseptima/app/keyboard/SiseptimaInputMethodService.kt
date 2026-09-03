package com.siseptima.app.keyboard

import android.inputmethodservice.InputMethodService
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.siseptima.app.R
import com.siseptima.app.ai.ClaudeClient
import com.siseptima.app.ai.ClaudeResult
import com.siseptima.app.ai.SuggestionRepository
import com.siseptima.app.data.SecureStore
import com.siseptima.app.speech.SpeechRecognitionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private val DEFAULT_QUICK_CHIPS = listOf("Hola", "Gracias", "Cómo estás", "Sí", "No", "Ayuda")

/**
 * A system-wide keyboard (InputMethodService) that mirrors the app's assistant:
 * a QWERTY layout plus a row of AI-suggested quick replies, and a mic button
 * that listens to the conversation to refresh those suggestions.
 */
@Suppress("DEPRECATION")
class SiseptimaInputMethodService : InputMethodService(), KeyboardView.OnKeyboardActionListener {

    private lateinit var keyboardView: KeyboardView
    private lateinit var qwertyKeyboard: Keyboard
    private lateinit var symbolsKeyboard: Keyboard
    private lateinit var chipContainer: LinearLayout
    private lateinit var micButton: ImageButton

    private var isShifted = false
    private var isSymbols = false
    private var isListening = false

    private var speechManager: SpeechRecognitionManager? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreateInputView(): View {
        val container = LayoutInflater.from(this).inflate(R.layout.keyboard_container, null)

        chipContainer = container.findViewById(R.id.chip_container)
        micButton = container.findViewById(R.id.mic_button)
        keyboardView = container.findViewById(R.id.keyboard_view)

        qwertyKeyboard = Keyboard(this, R.xml.qwerty)
        symbolsKeyboard = Keyboard(this, R.xml.symbols)
        keyboardView.keyboard = qwertyKeyboard
        keyboardView.setOnKeyboardActionListener(this)

        micButton.setOnClickListener { toggleListening() }

        renderChips(DEFAULT_QUICK_CHIPS)

        return container
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isSymbols = false
        isShifted = false
        keyboardView.keyboard = qwertyKeyboard
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        speechManager?.destroy()
        serviceScope.cancel()
    }

    // --- Key handling -------------------------------------------------------

    override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
        val ic = currentInputConnection ?: return
        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> ic.deleteSurroundingText(1, 0)
            Keyboard.KEYCODE_SHIFT -> isShifted = !isShifted
            Keyboard.KEYCODE_MODE_CHANGE -> {
                isSymbols = !isSymbols
                keyboardView.keyboard = if (isSymbols) symbolsKeyboard else qwertyKeyboard
            }
            Keyboard.KEYCODE_DONE -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            else -> {
                var char = primaryCode.toChar()
                if (isShifted && char.isLetter()) {
                    char = char.uppercaseChar()
                    isShifted = false
                }
                ic.commitText(char.toString(), 1)
            }
        }
    }

    override fun onPress(primaryCode: Int) = Unit
    override fun onRelease(primaryCode: Int) = Unit
    override fun onText(text: CharSequence?) = Unit
    override fun swipeLeft() = Unit
    override fun swipeRight() = Unit
    override fun swipeDown() = Unit
    override fun swipeUp() = Unit

    // --- Quick-reply chips ----------------------------------------------------

    private fun renderChips(chips: List<String>) {
        chipContainer.removeAllViews()
        for (chip in chips) {
            val chipView = LayoutInflater.from(this)
                .inflate(R.layout.chip_item, chipContainer, false) as TextView
            chipView.text = chip
            chipView.setOnClickListener {
                currentInputConnection?.commitText("$chip ", 1)
            }
            chipContainer.addView(chipView)
        }
    }

    private fun toggleListening() {
        if (isListening) {
            stopListening()
        } else {
            startListening()
        }
    }

    private fun startListening() {
        val secureStore = SecureStore.getInstance(this)
        if (!secureStore.hasApiKey()) {
            return
        }
        if (speechManager == null) {
            speechManager = SpeechRecognitionManager(
                context = this,
                onResult = { text -> onHeardText(text) },
                onListeningChanged = { listening -> updateMicIndicator(listening) }
            )
        }
        isListening = true
        speechManager?.start()
    }

    private fun stopListening() {
        isListening = false
        speechManager?.stop()
        updateMicIndicator(false)
    }

    private fun updateMicIndicator(listening: Boolean) {
        micButton.isSelected = listening
        micButton.alpha = if (listening) 1f else 0.7f
    }

    private fun onHeardText(text: String) {
        val secureStore = SecureStore.getInstance(this)
        serviceScope.launch {
            val repository = SuggestionRepository(ClaudeClient(secureStore.apiKey))
            when (val result = repository.generateQuickChips(text, secureStore.userProfile)) {
                is ClaudeResult.Success -> renderChips(result.value)
                is ClaudeResult.Failure -> Unit
            }
        }
    }
}
