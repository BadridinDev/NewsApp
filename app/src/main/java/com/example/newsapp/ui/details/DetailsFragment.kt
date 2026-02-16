package com.example.newsapp.ui.details

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.newsapp.R
import com.google.android.material.appbar.MaterialToolbar

class DetailsFragment : Fragment(R.layout.fragment_details) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvMeta = view.findViewById<TextView>(R.id.tvMeta)
        val tvDescription = view.findViewById<TextView>(R.id.tvDescription)
        val btnOpen = view.findViewById<Button>(R.id.btnOpenInBrowser)

        // Back (назад)
        toolbar.setNavigationIcon(android.R.drawable.ic_media_previous)
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        val title = arguments?.getString("title").orEmpty()
        val subtitle = arguments?.getString("subtitle").orEmpty()
        val description = arguments?.getString("description").orEmpty()
        val url = arguments?.getString("url").orEmpty()

        tvTitle.text = title
        tvMeta.text = subtitle
        tvDescription.text = description

        btnOpen.setOnClickListener {
            if (url.isNotBlank()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            }
        }
    }
}
