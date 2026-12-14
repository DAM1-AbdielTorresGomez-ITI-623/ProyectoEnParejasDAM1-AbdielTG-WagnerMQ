package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.ItemCategory
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.viewmodel.ItemViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel by viewModels<ItemViewModel> { ItemViewModel.Factory(application) }
    private var selectedCategory: ItemCategory? = null

    private lateinit var searchInput: EditText
    private lateinit var itemsAdapter: ExploreItemAdapter
    private lateinit var emptyMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        setContentView(R.layout.activity_main)
        NavigationUtil.applyInsets(this)

        searchInput = findViewById(R.id.inputSearchItems)
        val itemsList = findViewById<RecyclerView>(R.id.exploreItemsList)
        itemsAdapter = ExploreItemAdapter(emptyList()) { item ->
            val intent = Intent(this, ItemDetailActivity::class.java)
            intent.putExtra(PublishItemActivity.EXTRA_ITEM_ID, item.id)
            startActivity(intent)
        }
        itemsList.layoutManager = LinearLayoutManager(this)
        itemsList.adapter = itemsAdapter
        emptyMessage = findViewById(R.id.exploreEmptyMessage)

        setSearchListener()
        setCategoryFilters()
        NavigationUtil.bind(this)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { showItems() }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::searchInput.isInitialized) showItems()
    }

    private fun setSearchListener() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                showItems()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setCategoryFilters() {
        val filterIds = intArrayOf(R.id.categoryChip0, R.id.categoryChip1,
            R.id.categoryChip2, R.id.categoryChip3, R.id.categoryChip4)
        val categories = arrayOf<ItemCategory?>(null, ItemCategory.HOME,
            ItemCategory.BABY, ItemCategory.ELECTRONICS, ItemCategory.SPARE_PARTS)

        for (index in filterIds.indices) {
            findViewById<TextView>(filterIds[index]).setOnClickListener {
                selectedCategory = categories[index]
                updateFilters(filterIds, index)
                showItems()
            }
        }
        updateFilters(filterIds, 0)
    }

    private fun updateFilters(ids: IntArray, selected: Int) {
        for (index in ids.indices) {
            val chip = findViewById<TextView>(ids[index])
            chip.setBackgroundResource(if (index == selected) R.drawable.bg_pill_on else R.drawable.bg_pill)
            chip.setTextColor(ContextCompat.getColor(this,
                if (index == selected) R.color.rota_white else R.color.rota_gray))
        }
    }

    private fun showItems() {
        val search = searchInput.text.toString().trim()
        val items = viewModel.items.value.filter { item ->
            (selectedCategory == null || item.category == selectedCategory) &&
                (search.isEmpty() || item.title.contains(search, true) ||
                    item.description.contains(search, true))
        }

        itemsAdapter.updateItems(items)
        emptyMessage.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        if (items.isEmpty()) {
            emptyMessage.setText(if (search.isEmpty() && selectedCategory == null)
                R.string.TextNoItems else R.string.TextNoResults)
        }
    }
}
