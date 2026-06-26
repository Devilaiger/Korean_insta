package com.seoulentertainment.app.ui.insta

import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.seoulentertainment.app.databinding.FragmentInstaBinding
import com.seoulentertainment.app.ui.BaseFragment

class InstaFragment : BaseFragment<FragmentInstaBinding>(
    BaseFragment.BindingCreator.Inflate(FragmentInstaBinding::inflate)
) {

    override fun fixLayout(view: View) = Unit

    override fun onBindingCreated(binding: FragmentInstaBinding) {
        binding.instaBtnSearch.setOnClickListener {
            val query = binding.instaSearchInput.text?.toString()?.trim() ?: ""
            if (query.isNotEmpty()) {
                Toast.makeText(context, "Searching for profile: $query", Toast.LENGTH_SHORT).show()
            }
        }

        binding.instaBtnUpload.setOnClickListener {
            Toast.makeText(context, "Upload feature coming soon in Step 2!", Toast.LENGTH_SHORT).show()
        }
    }
}
