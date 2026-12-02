package edu.stevens.cs597.seatfinder

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class FavoriteSeatsActivity : AppCompatActivity() {

    private lateinit var listContainer: LinearLayout
    private lateinit var emptyText: TextView
    private lateinit var clearAllButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorite_seats)
        FavoriteSeats.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listContainer = findViewById(R.id.favorites_list)
        emptyText = findViewById(R.id.text_empty)
        clearAllButton = findViewById(R.id.button_clear_all)

        findViewById<Button>(R.id.button_back).setOnClickListener {
            finish()
        }

        clearAllButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear all favorites?")
                .setMessage("This removes every seat from your favorites. You won't be notified about them anymore.")
                .setPositiveButton("Clear All") { _, _ ->
                    FavoriteSeats.clear()
                    showFavorites()
                    Toast.makeText(this, "All favorites cleared", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    // Refresh every time we come back (e.g. after unfavoriting on the seat detail page)
    override fun onResume() {
        super.onResume()
        showFavorites()
    }

    private fun showFavorites() {
        listContainer.removeAllViews()
        val favorites = FavoriteSeats.all()

        emptyText.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
        listContainer.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE
        clearAllButton.isEnabled = favorites.isNotEmpty()

        favorites.forEach { (floor, seat) ->
            listContainer.addView(makeSeatCard(floor, seat))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun makeSeatCard(floor: Floor, seat: Seat): View {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
            radius = dp(12).toFloat()
            cardElevation = dp(2).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener {
                startActivity(SeatDetailActivity.newIntent(this@FavoriteSeatsActivity, floor.id, seat.id))
            }
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(8), dp(12))
        }

        val star = TextView(this).apply {
            text = "★"
            textSize = 26f
            setTextColor(Color.parseColor("#FFC107"))
            setPadding(0, 0, dp(12), 0)
        }

        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        texts.addView(TextView(this).apply {
            text = "Seat ${seat.id}"
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
        })
        texts.addView(TextView(this).apply {
            text = "${floor.label} · Noise ${floor.noiseLevel}/5"
            textSize = 14f
        })
        texts.addView(TextView(this).apply {
            if (seat.isAvailable) {
                text = "Available now"
                setTextColor(Color.parseColor("#2E9E5B"))
            } else {
                text = "Taken"
                setTextColor(Color.parseColor("#757575"))
            }
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
        })

        val removeButton = MaterialButton(
            this, null, androidx.appcompat.R.attr.borderlessButtonStyle
        ).apply {
            text = getString(R.string.remove)
            setOnClickListener {
                FavoriteSeats.remove(floor.id, seat.id)
                showFavorites()
                Toast.makeText(this@FavoriteSeatsActivity, "Seat ${seat.id} removed from favorites", Toast.LENGTH_SHORT).show()
            }
        }

        row.addView(star)
        row.addView(texts)
        row.addView(removeButton)
        card.addView(row)
        return card
    }
}