package com.example.arrayadapter

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), AdapterView.OnItemClickListener {

    private lateinit var firstNames: Array<String>
    private lateinit var lastNames: Array<String>
    private lateinit var people: MutableList<String>
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var etName: EditText
    private var selectedPosition: Int = ListView.INVALID_POSITION

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etName = findViewById(R.id.etName)
        val lvPeople = findViewById<ListView>(R.id.people)

        firstNames = resources.getStringArray(R.array.first_names)
        lastNames = resources.getStringArray(R.array.last_names)

        people = MutableList(INITIAL_PEOPLE_COUNT) { generateRandomPerson() }

        adapter = object : ArrayAdapter<String>(this, R.layout.item, people) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val colorRes = if (position == selectedPosition) {
                    R.color.item_selected
                } else {
                    R.color.item
                }
                view.setBackgroundColor(ContextCompat.getColor(context, colorRes))
                return view
            }
        }

        lvPeople.adapter = adapter
        lvPeople.onItemClickListener = this
    }

    override fun onItemClick(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        selectedPosition = position
        adapter.notifyDataSetChanged()
    }

    fun onAddPersonClick(view: View) {
        val inputName = etName.text.toString().trim()
        val newPerson = inputName.ifEmpty { generateRandomPerson() }
        people.add(newPerson)
        etName.text.clear()
        adapter.notifyDataSetChanged()
    }

    private fun generateRandomPerson(): String {
        return "${firstNames.random()} ${lastNames.random()}"
    }

    companion object {
        private const val INITIAL_PEOPLE_COUNT = 25
    }
}
