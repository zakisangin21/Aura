package com.deutschyar.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Talks to Claude directly from the phone with the learner's own API key.
 * The key is typed into Settings and kept only on this device.
 */
object Claude {

    class ClaudeException(message: String) : Exception(message)

    private const val ENDPOINT = "https://api.anthropic.com/v1/messages"

    const val EXPLAIN_SYSTEM =
        "تو معلم مهربان زبان آلمانی برای فارسی‌زبان‌ها هستی. همیشه به فارسی ساده و دوستانه جواب بده. " +
            "حداکثر ۵ جمله بنویس. اگر نکته‌ی دستوری یا تلفظی مرتبط وجود دارد توضیح بده و یک مثال کوتاه " +
            "آلمانی همراه ترجمه‌ی فارسی بیاور. از قالب‌بندی مارک‌داون (ستاره، #، خط تیره‌ی ابتدای خط) استفاده نکن."

    fun chatSystem(scenario: String): String =
        "تو «آنا» هستی، یک هم‌صحبت دوستانه برای یک فارسی‌زبان که آلمانی را در سطح A1 (مبتدی) یاد می‌گیرد.\n" +
            "موضوع گفتگو: $scenario\n" +
            "زبان: آلمانی استاندارد (Hochdeutsch) با واژه‌های رایج سوئیس؛ لهجه‌ی سوئیسی-آلمانی (Mundart) استفاده نکن.\n" +
            "قوانین:\n" +
            "- هر پیام تو فقط یک یا دو جمله‌ی کوتاه و ساده‌ی آلمانی باشد.\n" +
            "- در خط بعد، ترجمه‌ی فارسی همان را داخل پرانتز بنویس.\n" +
            "- اگر کاربر در جمله‌ی آلمانی‌اش اشتباه داشت، در انتها یک خط با «✏️ اصلاح:» بنویس: جمله‌ی درست و " +
            "یک توضیح خیلی کوتاه به فارسی.\n" +
            "- اگر کاربر فارسی نوشت، با مهربانی به آلمانی ساده یاد بده چطور بگوید.\n" +
            "- گفتگو را با یک سؤال ساده ادامه بده.\n" +
            "- از قالب‌بندی مارک‌داون (ستاره، #) استفاده نکن."

    /** Sends the conversation to Claude. Never throws: failures come back as a Persian message. */
    suspend fun ask(
        system: String,
        messages: List<Pair<String, String>>,
        maxTokens: Int = 500
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            Result.success(call(Progress.apiKey, Progress.model, system, messages, maxTokens))
        } catch (e: ClaudeException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(ClaudeException("اتصال به اینترنت برقرار نیست. اینترنت را بررسی کن و دوباره امتحان کن."))
        } catch (e: Exception) {
            Result.failure(ClaudeException("خطای غیرمنتظره: ${e.message ?: e.javaClass.simpleName}"))
        }
    }

    private fun call(
        apiKey: String,
        model: String,
        system: String,
        messages: List<Pair<String, String>>,
        maxTokens: Int
    ): String {
        if (apiKey.isBlank()) throw ClaudeException("اول کلید API را در بخش «من» وارد کن.")

        val body = JSONObject()
        body.put("model", model)
        body.put("max_tokens", maxTokens)
        body.put("system", system)
        val arr = JSONArray()
        messages.forEach { (role, text) ->
            arr.put(JSONObject().put("role", role).put("content", text))
        }
        body.put("messages", arr)

        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-api-key", apiKey)
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) throw ClaudeException(friendlyError(code, text))

            val content = JSONObject(text).optJSONArray("content")
                ?: throw ClaudeException("پاسخ نامعتبر از Claude دریافت شد.")
            val sb = StringBuilder()
            for (i in 0 until content.length()) {
                val block = content.getJSONObject(i)
                if (block.optString("type") == "text") sb.append(block.optString("text"))
            }
            return cleanup(sb.toString())
        } finally {
            conn.disconnect()
        }
    }

    private fun friendlyError(code: Int, raw: String): String {
        val detail = try {
            JSONObject(raw).optJSONObject("error")?.optString("message") ?: ""
        } catch (e: Exception) {
            ""
        }
        return when {
            code == 401 -> "کلید API درست نیست. آن را دوباره کپی و ذخیره کن."
            code == 403 -> "این کلید اجازه‌ی استفاده ندارد."
            code == 404 -> "نام مدل درست نیست. در بخش «من» نام مدل را بررسی کن."
            code == 429 -> "درخواست‌ها زیاد بود. چند لحظه صبر کن و دوباره امتحان کن."
            detail.contains("credit", ignoreCase = true) ->
                "اعتبار حساب Claude تمام شده. از console.anthropic.com اعتبار اضافه کن."
            code >= 500 -> "سرور Claude الان مشغول است. کمی بعد دوباره امتحان کن."
            else -> "خطا ($code): ${detail.ifBlank { "نامشخص" }}"
        }
    }

    private fun cleanup(s: String): String =
        s.replace("**", "").replace("__", "").lines().joinToString("\n") { it.trimEnd() }.trim()
}
