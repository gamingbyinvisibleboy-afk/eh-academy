package com.ethicalhacking.feature.quiz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.database.EHDatabase
import com.ethicalhacking.core.database.entity.QuizResultEntity
import com.ethicalhacking.core.gamification.engine.XpEngine
import com.ethicalhacking.core.gamification.model.HeartsState
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import com.ethicalhacking.core.gamification.repository.HeartsRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.InputStreamReader

sealed class QuizUiState {
    object Loading : QuizUiState()
    data class Question(
        val question: QuizQuestion,
        val index: Int,
        val total: Int,
        val selectedOption: Int? = null,
        val isAnswered: Boolean = false,
        val score: Int = 0,
    ) : QuizUiState()
    data class Result(
        val score: Int,
        val total: Int,
        val xpEarned: Int,
        val percentage: Int,
    ) : QuizUiState()
    data class Error(val message: String) : QuizUiState()
}

class QuizViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(app) {

    private val courseId: String = savedStateHandle["courseId"] ?: ""
    private val topicId: String = savedStateHandle["topicId"] ?: ""
    private val gson = Gson()
    private val db = EHDatabase.getInstance(app)
    private val gamifyRepo = GamificationRepository(app)
    private val xpEngine = XpEngine(gamifyRepo)
    private val heartsRepo = HeartsRepository(app)

    private val _state = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    /** Shared heart pool (Duolingo-style): a wrong answer costs a heart; at 0 the
     *  quiz blocks until hearts refill. Same pool drives drills + lessons. */
    val hearts: StateFlow<HeartsState> = heartsRepo.heartsState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HeartsState())

    private var questions: List<QuizQuestion> = emptyList()
    private var currentIndex = 0
    private var score = 0

    init { loadQuiz() }

    private fun loadQuiz() {
        viewModelScope.launch {
            try {
                val assetName = "${courseId}_quiz.json"
                val stream = getApplication<Application>().assets.open(assetName)
                val quizData = gson.fromJson(InputStreamReader(stream), QuizData::class.java)
                questions = quizData.questions.filter { it.id.startsWith(topicId) || topicId.isEmpty() }.shuffled().take(10)
                if (questions.isEmpty()) {
                    _state.value = QuizUiState.Error("No questions available for this topic yet.")
                    return@launch
                }
                showQuestion(0)
            } catch (e: Exception) {
                _state.value = QuizUiState.Error("Quiz not available for this course yet.")
            }
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val current = _state.value as? QuizUiState.Question ?: return
        if (current.isAnswered) return
        if (hearts.value.isEmpty) return  // out of hearts → blocked (UI shows refill timer)
        val correct = optionIndex == questions[current.index].correctIndex
        if (correct) score++
        else viewModelScope.launch { heartsRepo.loseHeart() }  // wrong answer costs a heart
        _state.value = current.copy(selectedOption = optionIndex, isAnswered = true)
    }

    fun next() {
        val nextIdx = currentIndex + 1
        if (nextIdx >= questions.size) {
            finishQuiz()
        } else {
            currentIndex = nextIdx
            showQuestion(nextIdx)
        }
    }

    private fun showQuestion(idx: Int) {
        currentIndex = idx
        val current = _state.value
        val currentScore = if (current is QuizUiState.Question) current.score else score
        _state.value = QuizUiState.Question(
            question = questions[idx],
            index = idx,
            total = questions.size,
            score = currentScore,
        )
    }

    private fun finishQuiz() {
        viewModelScope.launch {
            xpEngine.onQuizComplete(score, questions.size)
            val xpEarned = when {
                score == questions.size -> 50
                score >= questions.size * 0.7 -> 25
                else -> 5
            }
            db.quizResultDao().insert(
                QuizResultEntity(
                    courseId = courseId,
                    topicId = topicId,
                    score = score,
                    totalQuestions = questions.size,
                    xpEarned = xpEarned,
                )
            )
            _state.value = QuizUiState.Result(
                score = score,
                total = questions.size,
                xpEarned = xpEarned,
                percentage = (score * 100 / questions.size.coerceAtLeast(1)),
            )
        }
    }
}
