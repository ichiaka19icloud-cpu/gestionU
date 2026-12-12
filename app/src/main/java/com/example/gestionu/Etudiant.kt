package com.example.gestionu

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Etudiant(
    val matricule: String, val nom: String, val prenom: String,
    val filiere: String, val telephone: String
)

// Données gardées en mémoire (perdues à la fermeture de l'application)
object Etudiants {
    val liste = mutableStateListOf<Etudiant>()
    var connecte by mutableStateOf(false)
}