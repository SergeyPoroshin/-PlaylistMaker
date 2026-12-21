package com.practicum.playlistmaker

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class SearchActivity : AppCompatActivity() {
    private lateinit var queryInput: EditText
    private var queryText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_search)

        val root = findViewById<View>(R.id.searchRoot)
        queryInput = findViewById(R.id.searchQuery)
        val clearButton = findViewById<View>(R.id.clearSearchButton)
        val navigation = findViewById<View>(R.id.searchNavigation)
        val navigationMenu = findViewById<BottomNavigationView>(R.id.searchNavigationMenu)

        val insetsController = WindowCompat.getInsetsController(window, root)
        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        insetsController.isAppearanceLightStatusBars = !isDark
        insetsController.isAppearanceLightNavigationBars = !isDark

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(
                left = safeArea.left,
                top = safeArea.top,
                right = safeArea.right,
                bottom = maxOf(safeArea.bottom, ime.bottom)
            )
            navigation.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(root)

        if (savedInstanceState == null) root.requestFocus()
        queryInput.doAfterTextChanged { text ->
            queryText = text?.toString().orEmpty()
            clearButton.isVisible = queryText.isNotEmpty()
            // TODO: search for tracks when the search data source is added.
        }

        clearButton.setOnClickListener {
            queryInput.text.clear()
            root.requestFocus()
            insetsController.hide(WindowInsetsCompat.Type.ime())
        }

        val tracks = ArrayList<Track>().apply {
            add(
                Track(
                    trackName = "Smells Like Teen Spirit",
                    artistName = "Nirvana",
                    trackTime = "5:01",
                    artworkUrl100 = "https://is5-ssl.mzstatic.com/image/thumb/Music115/v4/7b/58/c2/7b58c21a-2b51-2bb2-e59a-9bb9b96ad8c3/00602567924166.rgb.jpg/100x100bb.jpg",
                )
            )
            add(
                Track(
                    trackName = "Billie Jean",
                    artistName = "Michael Jackson",
                    trackTime = "4:35",
                    artworkUrl100 = "https://is5-ssl.mzstatic.com/image/thumb/Music125/v4/3d/9d/38/3d9d3811-71f0-3a0e-1ada-3004e56ff852/827969428726.jpg/100x100bb.jpg",
                )
            )
            add(
                Track(
                    trackName = "Stayin' Alive",
                    artistName = "Bee Gees",
                    trackTime = "4:10",
                    artworkUrl100 = "https://is4-ssl.mzstatic.com/image/thumb/Music115/v4/1f/80/1f/1f801fc1-8c0f-ea3e-d3e5-387c6619619e/16UMGIM86640.rgb.jpg/100x100bb.jpg",
                )
            )
            add(
                Track(
                    trackName = "Whole Lotta Love",
                    artistName = "Led Zeppelin",
                    trackTime = "5:33",
                    artworkUrl100 = "https://is2-ssl.mzstatic.com/image/thumb/Music62/v4/7e/17/e3/7e17e33f-2efa-2a36-e916-7f808576cf6b/mzm.fyigqcbs.jpg/100x100bb.jpg",
                )
            )
            add(
                Track(
                    trackName = "Sweet Child O'Mine",
                    artistName = "Guns N' Roses",
                    trackTime = "5:03",
                    artworkUrl100 = "https://is5-ssl.mzstatic.com/image/thumb/Music125/v4/a0/4d/c4/a04dc484-03cc-02aa-fa82-5334fcb4bc16/18UMGIM24878.rgb.jpg/100x100bb.jpg",
                )
            )
        }
        findViewById<RecyclerView>(R.id.tracksList).adapter = TrackAdapter(tracks)

        navigationMenu.setItemActiveIndicatorEnabled(false)
        navigationMenu.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.searchNavigationSearch -> true
                R.id.searchNavigationLibrary -> {
                    startActivity(Intent(this, MediaLibraryActivity::class.java))
                    false
                }
                R.id.searchNavigationSettings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_QUERY_TEXT, queryText)
        outState.putInt(KEY_SELECTION_START, queryInput.selectionStart)
        outState.putInt(KEY_SELECTION_END, queryInput.selectionEnd)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        val value = savedInstanceState.getString(KEY_QUERY_TEXT).orEmpty()
        queryInput.setText(value)

        val start = savedInstanceState.getInt(KEY_SELECTION_START, value.length)
        val end = savedInstanceState.getInt(KEY_SELECTION_END, value.length)
        if (start in 0..value.length && end in 0..value.length) {
            queryInput.setSelection(start, end)
        }
    }

    private companion object {
        const val KEY_QUERY_TEXT = "search.queryText"
        const val KEY_SELECTION_START = "search.selectionStart"
        const val KEY_SELECTION_END = "search.selectionEnd"
    }
}
