package com.example.recyclerviewk25

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var basePalette: List<Int>
    private var colorsList: MutableList<Int> = mutableListOf()
    private var isGridLayout = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Загружаем базовую палитру из res/values/colors.xml
        basePalette = resources.getIntArray(R.array.palette_colors).toList()
        colorsList = basePalette.toMutableList()

        val rv = findViewById<RecyclerView>(R.id.rview)

        // 1. Adapter + ViewHolder (с обработкой нажатия и долгого нажатия)
        lateinit var colorAdapter: ColorAdapter
        colorAdapter = ColorAdapter(
            inflater = LayoutInflater.from(this),
            onItemClick = { color ->
                val hex = getString(R.string.template, color)
                Toast.makeText(this, getString(R.string.toast_color_selected, hex), Toast.LENGTH_SHORT).show()
            },
            onItemLongClick = { color ->
                colorsList = colorsList.filterNot { it == color }.toMutableList()
                colorAdapter.submitList(colorsList.toList())
                val hex = getString(R.string.template, color)
                Toast.makeText(this, getString(R.string.toast_color_removed, hex), Toast.LENGTH_SHORT).show()
            }
        )

        // 2. LayoutManager
        rv.layoutManager = LinearLayoutManager(this)

        // 3. ItemDecorator
        val spacingPx = (12 * resources.displayMetrics.density).toInt()
        rv.setPadding(spacingPx / 2, spacingPx / 2, spacingPx / 2, spacingPx / 2)
        rv.addItemDecoration(ColorItemDecoration(spacingPx))

        // 4. ItemAnimator
        rv.itemAnimator = ColorItemAnimator()

        rv.adapter = colorAdapter
        colorAdapter.submitList(colorsList.toList())

        // Кнопки управления палитрой и отображением
        findViewById<MaterialButton>(R.id.btnPalette).setOnClickListener {
            colorsList = PaletteGenerator.generateHarmoniousPalette(count = 12).toMutableList()
            colorAdapter.submitList(colorsList.toList())
        }

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener {
            val newColor = PaletteGenerator.generateSingleColor(basePalette)
            colorsList = (listOf(newColor) + colorsList).toMutableList()
            colorAdapter.submitList(colorsList.toList()) {
                rv.scrollToPosition(0)
            }
        }

        findViewById<MaterialButton>(R.id.btnShuffle).setOnClickListener {
            colorsList = colorsList.shuffled().toMutableList()
            colorAdapter.submitList(colorsList.toList())
        }

        val btnLayout = findViewById<MaterialButton>(R.id.btnLayout)
        btnLayout.setOnClickListener {
            isGridLayout = !isGridLayout
            rv.layoutManager = if (isGridLayout) {
                btnLayout.setText(R.string.btn_layout_linear)
                GridLayoutManager(this, 2)
            } else {
                btnLayout.setText(R.string.btn_layout_grid)
                LinearLayoutManager(this)
            }
        }
    }
}
