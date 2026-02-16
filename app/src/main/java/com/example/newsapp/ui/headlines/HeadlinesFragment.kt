package com.example.newsapp.ui.headlines

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.R
import com.example.newsapp.ui.common.ArticleAdapter
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HeadlinesFragment : Fragment(R.layout.fragment_headlines) {

    private val viewModel: HeadlinesViewModel by viewModels()
    private lateinit var adapter: ArticleAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val rv = view.findViewById<RecyclerView>(R.id.rvHeadlines)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val errorBlock = view.findViewById<LinearLayout>(R.id.errorBlock)
        val tvError = view.findViewById<TextView>(R.id.tvError)
        val btnRetry = view.findViewById<Button>(R.id.btnRetry)

        // Toolbar search
        toolbar.menu.clear()
        toolbar.inflateMenu(R.menu.menu_headlines)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_search -> {
                    findNavController().navigate(R.id.action_headlines_to_search)
                    true
                }
                else -> false
            }
        }

        adapter = ArticleAdapter { article ->
            val args = Bundle().apply {
                putString("title", article.title)
                putString("subtitle", article.subtitle)
                putString("description", article.description)
                putString("url", article.url)
            }
            findNavController().navigate(R.id.action_headlines_to_details, args)
        }
        rv.adapter = adapter

        btnRetry.setOnClickListener { viewModel.refresh() }

        // 1) Подписка на КЭШ: показывается сразу
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cachedItems.collectLatest { items ->
                if (items.isNotEmpty()) {
                    rv.visibility = View.VISIBLE
                    adapter.submitList(items)
                }
            }
        }

        // 2) Состояния сети (loading/error)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collectLatest { st ->
                when (st) {
                    is HeadlinesUiState.Loading -> {
                        progress.visibility = View.VISIBLE
                        errorBlock.visibility = View.GONE
                        // rv не скрываем, если там уже кэш
                    }
                    is HeadlinesUiState.Error -> {
                        progress.visibility = View.GONE
                        errorBlock.visibility = View.VISIBLE
                        tvError.text = st.message
                    }
                    is HeadlinesUiState.Data -> {
                        progress.visibility = View.GONE
                        errorBlock.visibility = View.GONE
                    }
                }
            }
        }

        // 3) При запуске: сначала кэш уже подписан, потом обновляем сеть
        viewModel.refresh()
    }
}
