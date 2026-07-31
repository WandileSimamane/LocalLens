package com.example.locallens.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object NewsDetailScreen {
    fun openArticleInBrowser(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open link.", Toast.LENGTH_SHORT).show()
        }
    }
}