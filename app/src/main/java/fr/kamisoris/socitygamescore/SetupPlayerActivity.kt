package fr.kamisoris.socitygamescore

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SetupPlayerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setupplayer)

        // 1. Récupère le jeu envoyé par MainActivity ("FARAWAY" par défaut)
        val jeuChoisi = intent.getStringExtra("JEU_CHOISI") ?: "FARAWAY"

        // Définit automatiquement le min et max de joueurs selon le jeu
        val minJoueurs = if (jeuChoisi == "FLOWERS") 1 else 2
        val maxJoueurs = if (jeuChoisi == "FLOWERS") 4 else 6

        val editNbJoueurs = findViewById<EditText>(R.id.numberplayer)
        val conteneurNoms = findViewById<LinearLayout>(R.id.playernamefield)
        val btnValider = findViewById<Button>(R.id.validatesetupplayer)

        editNbJoueurs.hint = "$minJoueurs - $maxJoueurs"

        // 2. Génère les champs dès qu'on tape un chiffre autorisé
        editNbJoueurs.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                conteneurNoms.removeAllViews()
                val nb = s.toString().toIntOrNull() ?: return

                if (nb in minJoueurs..maxJoueurs) {
                    for (i in 1..nb) {
                        val champNom = EditText(this@SetupPlayerActivity)
                        champNom.hint = "Joueur $i"
                        champNom.textSize = 18f
                        champNom.minHeight = 48
                        champNom.isSingleLine = true

                        // 👇 ICI : Application du style royal doré et sombre
                        champNom.setBackgroundResource(R.drawable.champ_dore)
                        champNom.setTextColor(Color.parseColor("#F5F0E6"))
                        champNom.setHintTextColor(Color.parseColor("#80D4AF37"))
                        champNom.setPadding(36, 24, 36, 24)

                        val params = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        params.setMargins(0, 12, 0, 12)
                        champNom.layoutParams = params

                        conteneurNoms.addView(champNom)
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 3. Valide et ouvre la bonne feuille de score
        btnValider.setOnClickListener {
            val nb = editNbJoueurs.text.toString().toIntOrNull() ?: 0
            if (nb !in minJoueurs..maxJoueurs) {
                Toast.makeText(
                    this,
                    "Entrez un nombre de joueurs entre $minJoueurs et $maxJoueurs",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val listeNoms = ArrayList<String>()
            for (i in 0 until conteneurNoms.childCount) {
                val champ = conteneurNoms.getChildAt(i) as EditText
                val nom = champ.text.toString().trim()
                listeNoms.add(if (nom.isEmpty()) "Joueur ${i + 1}" else nom)
            }

            // Choisit l'activité cible selon le jeu cliqué à l'accueil
            val activiteCible = when (jeuChoisi) {
                "FLOWERS" -> FlowerActivity::class.java
                else -> FarawayActivity::class.java
            }

            val intent = Intent(this, activiteCible)
            intent.putStringArrayListExtra("LISTE_JOUEURS", listeNoms)
            startActivity(intent)
        }
    }
}
