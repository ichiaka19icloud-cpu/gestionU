package com.example.gestionu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gestionu.ui.theme.GestionUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GestionUTheme { App() } }
    }
}

private val onglets = listOf(
    Triple("accueil", "Accueil", Icons.Default.Home),
    Triple("connexion", "Connexion", Icons.Default.Lock),
    Triple("inscription", "Inscriptions", Icons.Default.Add),
    Triple("recherche", "Recherche", Icons.Default.Search)
)

@Composable
fun App() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(bottomBar = {
        NavigationBar {
            onglets.forEach { (r, nom, icone) ->
                NavigationBarItem(
                    selected = route == r,
                    onClick = { nav.navigate(r) { popUpTo("accueil"); launchSingleTop = true } },
                    icon = { Icon(icone, nom) },
                    label = { Text(nom) }
                )
            }
        }
    }) { pad ->
        NavHost(nav, "accueil", Modifier.padding(pad)) {
            composable("accueil") { Accueil() }
            composable("connexion") { Connexion() }
            composable("inscription") { Inscription() }
            composable("recherche") { Recherche { nav.navigate("details/$it") } }
            composable("details/{m}") { Details(it.arguments?.getString("m") ?: "") { nav.popBackStack() } }
        }
    }
}

@Composable
fun Page(titre: String, contenu: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titre, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        contenu()
    }

@Composable
fun Champ(label: String, v: String, ch: (String) -> Unit) =
    OutlinedTextField(v, ch, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())

@Composable
fun Accueil() = Page("Gestion des étudiants") {
    Text("Étudiants inscrits : ${Etudiants.liste.size}")
    Text(if (Etudiants.connecte) "Vous êtes connecté." else "Vous n'êtes pas connecté.")
}

@Composable
fun Connexion() {
    var email by remember { mutableStateOf("") }
    var mdp by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Page("Connexion") {
        Champ("E-mail", email) { email = it }
        OutlinedTextField(
            mdp, { mdp = it }, label = { Text("Mot de passe") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
        )
        Button({
            val ok = email == "admin@gestionu.ml" && mdp == "1234"
            Etudiants.connecte = ok
            msg = if (ok) "Connexion réussie." else "E-mail ou mot de passe incorrect."
        }) { Text("Se connecter") }
        Text(msg)
        Text("Démonstration : admin@gestionu.ml / 1234")
    }
}

@Composable
fun Inscription() {
    var matricule by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }
    var prenom by remember { mutableStateOf("") }
    var filiere by remember { mutableStateOf("") }
    var tel by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Page("Inscription") {
        Champ("Matricule", matricule) { matricule = it }
        Champ("Nom", nom) { nom = it }
        Champ("Prénom", prenom) { prenom = it }
        Champ("Filière", filiere) { filiere = it }
        Champ("Téléphone", tel) { tel = it }
        Button({
            when {
                matricule.isBlank() || nom.isBlank() || prenom.isBlank() ->
                    msg = "Matricule, nom et prénom sont obligatoires."
                Etudiants.liste.any { it.matricule == matricule.trim() } ->
                    msg = "Ce matricule existe déjà."
                else -> {
                    Etudiants.liste.add(Etudiant(matricule.trim(), nom.trim(), prenom.trim(), filiere.trim(), tel.trim()))
                    matricule = ""; nom = ""; prenom = ""; filiere = ""; tel = ""
                    msg = "Étudiant inscrit."
                }
            }
        }) { Text("Inscrire") }
        Text(msg)
    }
}

@Composable
fun Recherche(ouvrir: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    Page("Recherche") {
        Champ("Nom, prénom ou matricule", q) { q = it }
        val trouves = Etudiants.liste.filter {
            "${it.matricule} ${it.prenom} ${it.nom}".contains(q.trim(), ignoreCase = true)
        }
        if (trouves.isEmpty()) Text("Aucun étudiant trouvé.")
        trouves.forEach { e ->
            TextButton({ ouvrir(e.matricule) }) { Text("${e.prenom} ${e.nom} (${e.matricule})") }
        }
    }
}

@Composable
fun Details(matricule: String, retour: () -> Unit) {
    val e = Etudiants.liste.find { it.matricule == matricule }
    Page("Fiche de l'étudiant") {
        if (e == null) Text("Étudiant introuvable.") else
            listOf(
                "Matricule" to e.matricule, "Nom" to e.nom, "Prénom" to e.prenom,
                "Filière" to e.filiere, "Téléphone" to e.telephone
            ).forEach { (l, v) ->
                Column {
                    Text(l, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(v.ifBlank { "—" })
                }
            }
        Button(retour) { Text("Retour") }
    }
}