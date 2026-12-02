package com.example.buscampus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.buscampus.data.remote.DetailApi
import com.example.buscampus.data.remote.NouvelleLigne
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun EcranAdmin(
    token: String?,
    connecter: (String) -> Unit,
    changerCompte: () -> Unit,
    publie: () -> Unit,
    retour: () -> Unit
) {
    var admin by remember(token) { mutableStateOf<Boolean?>(null) }
    var erreur by remember(token) { mutableStateOf<String?>(null) }
    var tentative by remember { mutableIntStateOf(0) }

    var numero by rememberSaveable { mutableStateOf("") }
    var trajet by rememberSaveable { mutableStateOf("") }
    var arrets by rememberSaveable { mutableStateOf("") }
    var departs by rememberSaveable { mutableStateOf("") }
    var envoi by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(token, tentative) {
        if (token != null) {
            erreur = null
            try {
                admin = DetailApi.service.profil("Bearer $token").admin
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                if (e.code() == 401) changerCompte()
                else erreur = "Impossible de vérifier les droits (${e.code()})."
            } catch (e: Exception) {
                erreur = "Impossible de joindre Spring."
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = retour, enabled = !envoi) { Text("← Retour") }
        Text("Espace administration", style = MaterialTheme.typography.headlineMedium)

        if (token == null) {
            Text("Connecte-toi avec le compte administrateur.")
            BoutonConnexion(onToken = connecter)
            return@Column
        }

        if (admin == null) {
            Text(erreur ?: "Vérification des droits…")
            if (erreur != null) {
                OutlinedButton(onClick = { tentative++ }) { Text("Réessayer") }
            }
            return@Column
        }

        if (admin == false) {
            Text("Ce compte peut consulter les lignes. La publication est réservée à l’administrateur.")
            OutlinedButton(onClick = changerCompte) { Text("Changer de compte") }
            return@Column
        }

        Text("Nouvelle ligne", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = numero, onValueChange = { numero = it },
            label = { Text("Numéro de ligne") }, placeholder = { Text("Ligne 3") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = trajet, onValueChange = { trajet = it },
            label = { Text("Trajet") }, placeholder = { Text("Résidence → Campus") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = arrets, onValueChange = { arrets = it },
            label = { Text("Arrêts dans l’ordre") },
            supportingText = { Text("Un arrêt par ligne, du départ au terminus.") },
            minLines = 3, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = departs, onValueChange = { departs = it },
            label = { Text("Heures de départ") },
            supportingText = { Text("Exemple : 07:30, 08:15, 09:00") },
            modifier = Modifier.fillMaxWidth()
        )

        erreur?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            enabled = !envoi,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val listeArrets = arrets.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val heures = departs.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }
                val format = Regex("([01][0-9]|2[0-3]):[0-5][0-9]")

                if (numero.isBlank() || trajet.isBlank() || listeArrets.size < 2 ||
                    heures.isEmpty() || heures.any { !format.matches(it) }) {
                    erreur = "Indique le numéro, le trajet, au moins deux arrêts et une heure au format HH:mm."
                } else {
                    envoi = true
                    erreur = null
                    scope.launch {
                        try {
                            DetailApi.service.ajouter(
                                "Bearer $token",
                                NouvelleLigne(numero.trim(), trajet.trim(), listeArrets, heures)
                            )
                            publie()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: HttpException) {
                            when (e.code()) {
                                401 -> changerCompte()
                                403 -> erreur = "Ce compte ne peut pas publier."
                                409 -> erreur = "Ce numéro de ligne existe déjà."
                                400 -> erreur = "Vérifie les champs du formulaire."
                                else -> erreur = "Publication impossible (${e.code()})."
                            }
                        } catch (e: Exception) {
                            erreur = "Connexion interrompue. Actualise la liste pour vérifier la publication."
                        } finally {
                            envoi = false
                        }
                    }
                }
            }
        ) { Text(if (envoi) "Publication…" else "Publier la ligne") }

        TextButton(onClick = changerCompte, enabled = !envoi) {
            Text("Changer de compte")
        }
    }
}