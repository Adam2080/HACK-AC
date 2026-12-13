package com.cart3r.hackac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Ink = Color(0xFF08080B)
private val Panel = Color(0xFF171218)
private val Crimson = Color(0xFFFF304F)
private val Muted = Color(0xFFB8AEB2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { HackAcTheme { HackAcApp() } } }
}

@Composable private fun HackAcTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Crimson, background = Ink, surface = Panel, onPrimary = Color.White, onBackground = Color.White, onSurface = Color.White, secondary = Color(0xFFFF8292)), content = content)
}

@Composable private fun HackAcApp(vm: HackAcViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    var showSettings by remember { mutableStateOf(true) }
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("HACK AC", color = Crimson, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black); Text("مركز إدارة التوعية الأمنية", color = Muted, style = MaterialTheme.typography.labelMedium) }
                Surface(color = Color(0xFF25121A), shape = RoundedCornerShape(50)) { Text("● آمن", color = Color(0xFF8FE3A5), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelMedium) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MetricCard("إجمالي الصفحات", s.pages.size.toString(), Modifier.weight(1f))
                MetricCard("حالة النظام", if (s.apiBaseUrl.startsWith("https://") && s.adminToken.isNotBlank()) "متصل" else "غير مربوط", Modifier.weight(1f))
                MetricCard("الإصدار", "1.1", Modifier.weight(1f))
            }
            SectionCard("إعداد الاتصال", "أدخل بيانات Worker ورمز الإدارة مرة واحدة للاتصال بلوحة التحكم.") {
                OutlinedTextField(value = s.apiBaseUrl, onValueChange = vm::setApiBaseUrl, label = { Text("رابط Cloudflare Worker") }, placeholder = { Text("https://your-worker.workers.dev") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = s.adminToken, onValueChange = vm::setAdminToken, label = { Text("رمز الإدارة") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
                Button(onClick = { vm.refresh(); showSettings = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Crimson)) { Text("اتصال وتحديث لوحة التحكم") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("لوحة التحكم", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = vm::refresh) { Text(if (s.refreshing) "جارٍ التحديث…" else "تحديث", color = Crimson) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("صفحات نشطة", s.pages.size.toString(), Modifier.weight(1f))
                MetricCard("مدة الاحتفاظ", "30 يوماً", Modifier.weight(1f))
            }
            if (s.pages.isEmpty()) {
                SectionCard("لا توجد صفحات تدريب بعد", "اربط Worker ثم أنشئ أول صفحة توعوية. ستظهر الصفحات المنشأة هنا.") { Text("لا توجد بيانات للعرض حالياً.", color = Muted) }
            } else {
                s.pages.forEach { page ->
                    SectionCard(page.title, "تاريخ الإنشاء: ${page.createdAt.take(10)}") {
                        Text("المعرّف: ${page.id}", color = Muted, style = MaterialTheme.typography.bodySmall)
                        SelectionContainer { Text(page.url, color = Color(0xFF9DE3B0), style = MaterialTheme.typography.bodySmall) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { vm.delete(page.id) }) { Text("حذف الصفحة", color = Crimson) }
                        }
                    }
                }
            }
            SectionCard("إنشاء صفحة تدريب", "أنشئ صفحة توعوية واضحة الهوية. لا تستخدمها لانتحال علامة تجارية أو لطلب كلمات المرور.") {
                OutlinedTextField(value = s.title, onValueChange = vm::setTitle, label = { Text("عنوان الصفحة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = s.message, onValueChange = vm::setMessage, label = { Text("رسالة التوعية") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = s.buttonText, onValueChange = vm::setButtonText, label = { Text("نص الزر") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = vm::deploy, enabled = !s.loading, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Crimson)) {
                    if (s.loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else Text("إنشاء صفحة التدريب", fontWeight = FontWeight.Bold)
                }
                s.publicUrl?.let { Text("رابط الصفحة الجديدة:", color = Crimson, fontWeight = FontWeight.Bold); SelectionContainer { Text(it, color = Color(0xFF9DE3B0)) } }
            }
            s.notice?.let { Text(it, color = Color(0xFF8FE3A5)) }
            s.error?.let { Text("تنبيه: $it", color = Color(0xFFFF8292)) }
            Text("ملاحظة أمنية: لا تجمع كلمات مرور أو بيانات شخصية. استخدم المحاكاة بموافقة المشاركين فقط.", color = Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) { Text(label, color = Muted, style = MaterialTheme.typography.labelSmall); Text(value, color = Crimson, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) } }
}

@Composable private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(title, color = Crimson, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}
