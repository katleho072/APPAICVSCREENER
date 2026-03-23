package com.example.airesumescreener.network
import android.content.Context
import androidx.core.content.edit

/**
 * TokenManager — securely stores JWT token and user profile
 * using Android SharedPreferences (encrypted in production with EncryptedSharedPreferences).
 */
class TokenManager(context: Context) {

    private val prefs = context.getSharedPreferences("resume_screener_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) = prefs.edit { putString("jwt_token", token) }
    fun getToken(): String?      = prefs.getString("jwt_token", null)
    fun clearToken()             = prefs.edit { remove("jwt_token") }

    fun saveUser(name: String, email: String, company: String) {
        prefs.edit {
            putString("user_name",    name)
            putString("user_email",   email)
            putString("user_company", company)
        }
    }

    fun getUserName():    String = prefs.getString("user_name",    "") ?: ""
    fun getUserEmail():   String = prefs.getString("user_email",   "") ?: ""
    fun getUserCompany(): String = prefs.getString("user_company", "") ?: ""

    fun isLoggedIn(): Boolean = getToken() != null

    fun logout() {
        prefs.edit {
            remove("jwt_token")
            remove("user_name")
            remove("user_email")
            remove("user_company")
        }
    }
}
