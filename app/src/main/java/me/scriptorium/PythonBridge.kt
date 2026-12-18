package me.scriptorium

import com.chaquo.python.Python
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Tanak sloj između Kotlina i Python modula `scriptorium.bridge`. */
object PythonBridge {
    private val module by lazy { Python.getInstance().getModule("scriptorium.bridge") }

    private suspend fun call(fn: String, vararg args: Any?): Result<Any> =
        withContext(Dispatchers.IO) {
            try {
                val r = JSONObject(module.callAttr(fn, *args).toString())
                if (r.getBoolean("ok")) Result.success(r.get("data"))
                else Result.failure(Exception(r.getString("error")))
            } catch (e: Exception) {
                Result.failure(Exception("Greška u Python sloju: ${e.message}"))
            }
        }

    suspend fun configure(preset: String, apiKey: String) = call("configure", preset, apiKey, "")

    suspend fun generate(kind: String, text: String, subject: String): Result<JSONObject> =
        call("generate", kind, text, subject, 5).map { it as JSONObject }

    suspend fun chat(message: String, context: String): Result<String> =
        call("chat", message, context).map { it.toString() }
}
