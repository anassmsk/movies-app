package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Créer le groupe Azure une seule fois
        AzureFaceApi.createPersonGroup(object : AzureFaceApi.Callback {
            override fun onSuccess(result: String?) {
                // Groupe créé ou déjà existant
            }

            override fun onError(error: String?) {
                // Groupe existe déjà - pas de problème
            }
        })

        // Aller directement au Login
        val intent = Intent(this@MainActivity, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}