package net.mnio.alpenstrandlaufer

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateUtils
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import net.mnio.alpenstrandlaufer.data.AirplaneSession
import net.mnio.alpenstrandlaufer.data.AppDatabase

class MainActivity : AppCompatActivity() {

    private val sessionDao by lazy { AppDatabase.getDatabase(this).sessionDao() }
    private val adapter by lazy { AirplaneSessionAdapter(emptyList(), onDelete) }
    private val airplaneButtonClickListener: (View) -> Unit = {
        // Apps cannot toggle airplane mode themselves, only the system can
        startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    private val onDelete: (AirplaneSession) -> Unit = { session ->
        lifecycleScope.launch {
            sessionDao.delete(session)
            Snackbar.make(findViewById(R.id.main), R.string.entry_deleted, Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.fab1)
                .setAction(R.string.undo) { lifecycleScope.launch { sessionDao.insert(session) } }
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initRootView()
        initView()
        observeData()
        startService()

        Log.d("App", "onCreate finished")
    }

    private fun initRootView() {
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initView() {
        val fab1: FloatingActionButton = findViewById(R.id.fab1)
        fab1.setOnClickListener(airplaneButtonClickListener)

        val recyclerView: RecyclerView = findViewById(R.id.recyclerSessions)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun observeData() {
        val status: TextView = findViewById(R.id.status)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { sessionDao.getAll().collect(adapter::updateData) }
                launch { AirplaneTracker(this@MainActivity).startTime.collect { status.text = statusText(it) } }
            }
        }
    }

    private fun statusText(start: Long?): String {
        if (start == null) return getString(R.string.status_off)
        val flags = DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_ALL
        return getString(R.string.status_on, DateUtils.formatDateTime(this, start, flags))
    }

    private fun startService() {
        val intent = Intent(this, AirplaneModeService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Log.d("App", "Start foreground service")
            startForegroundService(intent)
        } else {
            Log.d("App", "Start foreground service (legacy)")
            startService(intent)
        }
    }
}
