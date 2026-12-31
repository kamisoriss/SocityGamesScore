package fr.kamisoris.socitygamescore

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<ImageButton>(R.id.farawayscore).setOnClickListener {
            startActivity(Intent(this, SetupPlayerActivity::class.java))
        }
        findViewById<ImageButton>(R.id.Flowerscore).setOnClickListener {
            lancerSetup("FLOWERS")
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<android.widget.Button>(R.id.historique).setOnClickListener {
            startActivity(Intent(this, HistoriqueActivity::class.java))
        }

    }
    private fun lancerSetup(nomJeu: String) {
        val intent = Intent(this, SetupPlayerActivity::class.java)
        intent.putExtra("JEU_CHOISI", nomJeu)
        startActivity(intent)
    }
}