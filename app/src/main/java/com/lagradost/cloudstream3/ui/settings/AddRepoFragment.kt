package com.lagradost.cloudstream3.ui.settings

import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.lagradost.cloudstream3.plugins.PluginManager
import com.lagradost.cloudstream3.plugins.RepositoryManager
import com.lagradost.cloudstream3.ui.settings.extensions.RepositoryData
import kotlinx.coroutines.launch
import java.net.URI

/**
 * The only repository-related screen visible to users: paste a repo.json link and it is added and
 * all of its active extensions are installed in the background. Repository lists are never shown.
 */
class AddRepoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }

        fun text(value: String, size: Float, bold: Boolean = false) = TextView(ctx).apply {
            this.text = value
            textSize = size
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            content.addView(this)
        }

        text("إضافة رابط مستودع خاص", 22f, true)
        val spacer1 = TextView(ctx); spacer1.height = dp(12); content.addView(spacer1)
        text(
            "المستودعات الأساسية مفعّلة تلقائيًا وتُحدَّث في الخلفية.\n\nلإضافة مصادر خاصة بك، الصق رابط ملف repo.json أدناه وسيتم تحميل جميع إضافاته تلقائيًا.",
            15f
        )
        val spacer2 = TextView(ctx); spacer2.height = dp(20); content.addView(spacer2)

        val input = EditText(ctx).apply {
            hint = "https://example.com/repo.json"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            isSingleLine = true
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            content.addView(this, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }

        val status = TextView(ctx).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(14), 0, 0)
        }

        val button = Button(ctx).apply {
            text = "إضافة وتفعيل تلقائي"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(18) }
        }
        content.addView(button)
        content.addView(status)

        button.setOnClickListener {
            val raw = input.text.toString().trim()
            if (raw.isBlank()) {
                status.text = "الصق الرابط أولًا."
                return@setOnClickListener
            }
            button.isEnabled = false
            status.text = "جارٍ التحقق من الرابط وتحميل الإضافات في الخلفية... قد يستغرق هذا دقيقة."
            viewLifecycleOwner.lifecycleScope.launch {
                runCatching {
                    val parsed = runCatching { RepositoryManager.parseRepoUrl(raw) }.getOrNull() ?: raw
                    val url = parsed.trim()
                    if (!url.startsWith("http")) error("الرابط يجب أن يبدأ بـ https://")
                    val host = runCatching { URI(url).host }.getOrNull() ?: "repo"
                    val repo = RepositoryData(name = host, url = url)
                    RepositoryManager.addRepository(repo)
                    val count = PluginManager.installCustomRepoPlugins(requireActivity(), repo)
                    input.text.clear()
                    status.text = "تمت الإضافة! الإضافات الجاهزة من هذا الرابط: $count. يمكنك الرجوع للرئيسية واستخدامها الآن."
                }.onFailure { e ->
                    status.text = "تعذّر تحميل الرابط: ${e.message ?: "تحقق من الرابط ومن الإنترنت ثم حاول مرة أخرى."}"
                }
                button.isEnabled = true
            }
        }

        return ScrollView(ctx).apply {
            setBackgroundColor(Color.parseColor("#14161B"))
            addView(content)
        }
    }
}
