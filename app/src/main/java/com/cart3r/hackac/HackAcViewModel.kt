package com.cart3r.hackac

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cart3r.hackac.data.ApiFactory
import com.cart3r.hackac.data.DeployRequest
import com.cart3r.hackac.data.TrainingPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val apiBaseUrl: String = "", val adminToken: String = "",
    val title: String = "محاكاة التوعية الأمنية",
    val message: String = "هذه تجربة توعوية مصرح بها. لا تدخل كلمة مرور حقيقية أو أي بيانات حساسة.",
    val buttonText: String = "فهمت ذلك", val loading: Boolean = false,
    val refreshing: Boolean = false, val pages: List<TrainingPage> = emptyList(),
    val publicUrl: String? = null, val error: String? = null, val notice: String? = null
)

class HackAcViewModel : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()
    fun setApiBaseUrl(v: String) = _state.update { it.copy(apiBaseUrl = v, error = null) }
    fun setAdminToken(v: String) = _state.update { it.copy(adminToken = v, error = null) }
    fun setTitle(v: String) = _state.update { it.copy(title = v, error = null) }
    fun setMessage(v: String) = _state.update { it.copy(message = v, error = null) }
    fun setButtonText(v: String) = _state.update { it.copy(buttonText = v, error = null) }

    private fun apiOrError(): Pair<com.cart3r.hackac.data.HackAcApi?, String?> {
        val s = state.value
        if (!s.apiBaseUrl.startsWith("https://") || s.adminToken.isBlank()) return null to "أدخل رابط Worker يبدأ بـ https:// ورمز الإدارة."
        return try { ApiFactory.create(s.apiBaseUrl) to null } catch (e: Exception) { null to (e.message ?: "إعداد الاتصال غير صحيح.") }
    }
    fun refresh() {
        val (api, err) = apiOrError(); if (api == null) { _state.update { it.copy(error = err) }; return }
        val token = "Bearer ${state.value.adminToken}"
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true, error = null, notice = null) }
            try { val result = api.pages(token); _state.update { it.copy(pages = result.pages, refreshing = false) } }
            catch (e: Exception) { _state.update { it.copy(refreshing = false, error = e.message ?: "تعذر تحميل الحملات.") } }
        }
    }
    fun deploy() {
        val s = state.value; val (api, err) = apiOrError()
        if (api == null) { _state.update { it.copy(error = err) }; return }
        if (s.title.isBlank() || s.message.isBlank() || s.buttonText.isBlank()) { _state.update { it.copy(error = "أكمل جميع الحقول أولاً.") }; return }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, publicUrl = null, notice = null) }
            try {
                val result = api.deploy("Bearer ${s.adminToken}", DeployRequest(s.title, s.message, s.buttonText))
                _state.update { it.copy(loading = false, publicUrl = result.url, notice = "تم إنشاء صفحة التدريب بنجاح.") }
                refresh()
            } catch (e: Exception) { _state.update { it.copy(loading = false, error = e.message ?: "فشل النشر.") } }
        }
    }
    fun delete(id: String) {
        val (api, err) = apiOrError(); if (api == null) { _state.update { it.copy(error = err) }; return }
        val token = "Bearer ${state.value.adminToken}"
        viewModelScope.launch {
            try { api.delete(token, id); _state.update { it.copy(pages = it.pages.filterNot { p -> p.id == id }, notice = "تم حذف صفحة التدريب.", error = null) } }
            catch (e: Exception) { _state.update { it.copy(error = e.message ?: "تعذر الحذف.") } }
        }
    }
}
