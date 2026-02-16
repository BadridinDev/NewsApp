package com.example.newsapp.ui.search

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SearchView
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

class SearchFragment : Fragment(R.layout.fragment_search) {

    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: ArticleAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        val rv = view.findViewById<RecyclerView>(R.id.rvSearch)

        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val errorBlock = view.findViewById<LinearLayout>(R.id.errorBlock)
        val tvError = view.findViewById<TextView>(R.id.tvError)
        val btnRetry = view.findViewById<Button>(R.id.btnRetry)

        // Back
        toolbar.setNavigationIcon(android.R.drawable.ic_media_previous)
        toolbar.setNavigationOnClickListener { findNavController().popBackStack() }

        adapter = ArticleAdapter { article ->
            val args = Bundle().apply {
                putString("title", article.title)
                putString("subtitle", article.subtitle)
                putString("description", article.description)
                putString("url", article.url)
            }
            findNavController().navigate(R.id.action_search_to_details, args)
        }
        rv.adapter = adapter

        // SearchView callbacks
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.onQueryChanged(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.onQueryChanged(newText.orEmpty())
                return true
            }
        })

        btnRetry.setOnClickListener { viewModel.retry() }

        // UI state
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collectLatest { st ->
                when (st) {
                    is SearchUiState.Idle -> {
                        progress.visibility = View.GONE
                        errorBlock.visibility = View.GONE
                        rv.visibility = View.GONE
                    }

                    is SearchUiState.Loading -> {
                        progress.visibility = View.VISIBLE
                        errorBlock.visibility = View.GONE
                        // список можно не скрывать, но для простоты скрываем
                        rv.visibility = View.GONE
                    }

                    is SearchUiState.Error -> {
                        progress.visibility = View.GONE
                        errorBlock.visibility = View.VISIBLE
                        rv.visibility = View.GONE
                        tvError.text = st.message
                    }

                    is SearchUiState.Data -> {
                        progress.visibility = View.GONE
                        errorBlock.visibility = View.GONE
                        rv.visibility = View.VISIBLE
                        adapter.submitList(st.items)
                    }
                }
            }
        }
    }
}
